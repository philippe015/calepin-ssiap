package fr.philou.calepinssiap;

import android.content.Context;
import android.media.*;
import java.io.*;
import java.nio.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.*;
import org.json.JSONObject;
import org.vosk.Model;
import org.vosk.Recognizer;

final class VoiceTranscriber {
    static final String MODEL="vosk-model-small-fr-0.22";
    interface Progress {void update(int percent);}
    private VoiceTranscriber(){}
    private static void check(AtomicBoolean cancel)throws IOException{if(cancel.get()||Thread.currentThread().isInterrupted())throw new IOException("Annulé");}
    private static boolean ready(File dir){return new File(dir,"am/final.mdl").isFile()&&new File(dir,"conf/model.conf").isFile()&&new File(dir,"graph/HCLr.fst").isFile();}
    private static void remove(File f){File[] files=f.listFiles();if(files!=null)for(File child:files)remove(child);f.delete();}
    private static synchronized File model(Context ctx,AtomicBoolean cancel)throws Exception{
        File dest=new File(ctx.getFilesDir(),MODEL),stage=new File(ctx.getFilesDir(),MODEL+".install");
        if(ready(dest))return dest;
        remove(stage);
        if(ctx.getFilesDir().getUsableSpace()<160L*1024*1024)throw new IOException("Espace modèle insuffisant");
        if(!stage.mkdirs())throw new IOException("Installation modèle");
        try(ZipInputStream in=new ZipInputStream(ctx.getAssets().open(MODEL+".zip"))){
            long total=0;int count=0;byte[] buffer=new byte[32768];ZipEntry entry;
            String prefix=MODEL+"/",base=stage.getCanonicalPath()+File.separator;
            while((entry=in.getNextEntry())!=null){
                check(cancel);if(++count>2000)throw new IOException("Archive");
                String name=entry.getName();
                if(!name.startsWith(prefix))throw new IOException("Racine modèle inattendue");
                String rel=name.substring(prefix.length());if(rel.isEmpty())continue;
                File output=new File(stage,rel);
                if(!output.getCanonicalPath().startsWith(base))throw new IOException("Chemin invalide");
                if(entry.isDirectory()){if(!output.isDirectory()&&!output.mkdirs())throw new IOException("Dossier");continue;}
                File parent=output.getParentFile();if(!parent.isDirectory()&&!parent.mkdirs())throw new IOException("Dossier");
                try(OutputStream out=new FileOutputStream(output)){
                    int n;while((n=in.read(buffer))!=-1){check(cancel);total+=n;if(total>150L*1024*1024)throw new IOException("Modèle trop volumineux");out.write(buffer,0,n);}
                }
            }
            if(!ready(stage))throw new IOException("Modèle incomplet");
            remove(dest);if(!stage.renameTo(dest))throw new IOException("Installation impossible");return dest;
        }finally{remove(stage);}
    }
    static String transcribe(Context context,byte[] raw,AtomicBoolean cancel,Progress progress)throws Exception{
        check(cancel);File dir=model(context,cancel);check(cancel);
        // Decoder reads the recorded M4A directly in memory; no plaintext audio file.
        try(Model model=new Model(dir.getAbsolutePath());Recognizer recognizer=new Recognizer(model,16000.0f)){
            return decode(raw,recognizer,cancel,progress);
        }
    }
    private static String decode(byte[] raw,Recognizer rec,AtomicBoolean cancel,Progress progress)throws Exception{
        MediaExtractor extractor=new MediaExtractor();MediaCodec codec=null;AudioTools.MemorySource source=new AudioTools.MemorySource(raw);
        boolean started=false;
        StringBuilder text=new StringBuilder();
        try{
            extractor.setDataSource(source);
            MediaFormat format=null;
            for(int i=0;i<extractor.getTrackCount();i++){MediaFormat f=extractor.getTrackFormat(i);String mime=f.getString(MediaFormat.KEY_MIME);if(mime!=null&&mime.startsWith("audio/")){format=f;extractor.selectTrack(i);break;}}
            if(format==null)throw new IOException("Piste audio absente");
            long duration=format.containsKey(MediaFormat.KEY_DURATION)?format.getLong(MediaFormat.KEY_DURATION):0;
            format.setInteger(MediaFormat.KEY_PCM_ENCODING,AudioFormat.ENCODING_PCM_16BIT);
            codec=MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME));
            codec.configure(format,null,null,0);codec.start();started=true;
            int rate=format.getInteger(MediaFormat.KEY_SAMPLE_RATE),channels=format.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
            Resampler pcm=new Resampler(rate,channels,rec,text);
            MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
            boolean inputDone=false,outputDone=false;long last=android.os.SystemClock.elapsedRealtime();int previousPercent=-1;
            while(!outputDone){
                check(cancel);
                if(android.os.SystemClock.elapsedRealtime()-last>30000)throw new IOException("Décodeur bloqué");
                if(!inputDone){
                    int i=codec.dequeueInputBuffer(10000);
                    if(i>=0){ByteBuffer in=codec.getInputBuffer(i);if(in==null)throw new IOException("Entrée");in.clear();int n=extractor.readSampleData(in,0);
                        if(n<0){codec.queueInputBuffer(i,0,0,0,MediaCodec.BUFFER_FLAG_END_OF_STREAM);inputDone=true;}
                        else{codec.queueInputBuffer(i,0,n,extractor.getSampleTime(),0);extractor.advance();}
                    }
                }
                int j=codec.dequeueOutputBuffer(info,10000);
                if(j==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED){
                    MediaFormat f=codec.getOutputFormat();
                    int encoding=f.containsKey(MediaFormat.KEY_PCM_ENCODING)?f.getInteger(MediaFormat.KEY_PCM_ENCODING):AudioFormat.ENCODING_PCM_16BIT;
                    if(encoding!=AudioFormat.ENCODING_PCM_16BIT)throw new IOException("PCM non compatible");
                    pcm.configure(f.getInteger(MediaFormat.KEY_SAMPLE_RATE),f.getInteger(MediaFormat.KEY_CHANNEL_COUNT));last=android.os.SystemClock.elapsedRealtime();
                }else if(j>=0){
                    try{
                        ByteBuffer out=codec.getOutputBuffer(j);
                        if(out!=null&&info.size>0&&(info.flags&MediaCodec.BUFFER_FLAG_CODEC_CONFIG)==0){
                            out.position(info.offset);out.limit(info.offset+info.size);pcm.accept(out.slice().order(ByteOrder.LITTLE_ENDIAN));
                        }
                        outputDone=(info.flags&MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0;
                        int percent=duration>0?(int)Math.max(0,Math.min(99,info.presentationTimeUs*100/duration)):0;
                        if(percent!=previousPercent){previousPercent=percent;progress.update(percent);}
                        last=android.os.SystemClock.elapsedRealtime();
                    }finally{codec.releaseOutputBuffer(j,false);}
                }
            }
            pcm.flush();append(text,rec.getFinalResult());progress.update(100);
            return AudioTools.cleanTranscript(text.toString().trim());
        }finally{
            if(codec!=null){if(started)try{codec.stop();}catch(Exception ignored){}try{codec.release();}catch(Exception ignored){}}
            extractor.release();source.close();
        }
    }
    private static void append(StringBuilder text,String json)throws Exception{
        String part=new JSONObject(json).optString("text","").trim();
        if(part.isEmpty()||text.length()>=AudioTools.TRANSCRIPT_LIMIT)return;
        if(text.length()>0)text.append('\n');text.append(part);
        if(text.length()>AudioTools.TRANSCRIPT_LIMIT)text.setLength(AudioTools.TRANSCRIPT_LIMIT);
    }
    private static final class Resampler {
        private int rate,channels,used=0;private long frames=0,next=0;private int prior=0;
        private final short[] chunk=new short[4096];
        private final Recognizer recognizer;private final StringBuilder text;
        Resampler(int rate,int channels,Recognizer r,StringBuilder t)throws Exception{recognizer=r;text=t;configure(rate,channels);}
        void configure(int r,int c)throws IOException{
            if(r<8000||r>192000||c<1||c>8)throw new IOException("Format PCM");
            if(frames>0&&(rate!=r||channels!=c))throw new IOException("Changement de format audio");
            rate=r;channels=c;
        }
        void accept(ByteBuffer bytes)throws Exception{
            if(bytes.remaining()%(channels*2)!=0)throw new IOException("Bloc PCM incomplet");
            while(bytes.remaining()>=channels*2){
                int sum=0;for(int c=0;c<channels;c++)sum+=bytes.getShort();int value=sum/channels;
                if(frames==0){emit(value);next=rate;}
                else{
                    long target=frames*16000L,start=(frames-1)*16000L;
                    while(next<=target){
                        double fraction=(next-start)/16000.0;
                        emit((int)Math.round(prior+(value-prior)*fraction));next+=rate;
                    }
                }
                prior=value;frames++;
                if(frames>rate*901L)throw new IOException("Durée excessive");
            }
        }
        private void emit(int v)throws Exception{chunk[used++]=(short)Math.max(Short.MIN_VALUE,Math.min(Short.MAX_VALUE,v));if(used==chunk.length)flush();}
        void flush()throws Exception{if(used>0){if(recognizer.acceptWaveForm(chunk,used))append(text,recognizer.getResult());used=0;}}
    }
}
