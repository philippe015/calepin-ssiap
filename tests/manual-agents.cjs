const {test}=require('node:test'), A=require('node:assert/strict'),Q=require('../presentation/gestion/direction.js'),S=require('../presentation/gestion/sauvegarde.js');
const profile=(name,grade=2,availability='day',quota=100,aps=false)=>({name,grade,availability,quota,aps});
const create=()=>Q.prepare(123,'2026-12',Q.defaults({}));
const assertProfile=(s,i,p)=>{
 A.equal(Q.nameOf(i,s),p.name);A.equal(s.quotas[i],p.quota);A.equal(Q.rankOf(i),p.grade);
 for(let d=0;d<s.plan.length;d++){
 const k=s.plan[d].indexOf(i);if(k<0)continue;
 A(Q.compatible(i,k,s,d));A(Q.availableShift(i,k,s));A(d>=s.joined[i]);
 } A(Q.valid(JSON.parse(JSON.stringify(s))));
};
test('Préparation: recrutement enregistré, qualification, contrat, jour/nuit et compatibilité sauvegarde',()=>{
 const r=Q.defaults({});r.recruits=[profile('Élodie & Martin',2,'night',75),profile('Pierre Test',0,'day',100,true)];
 const s=Q.prepare(123,'2026-12',r);
 A.equal(s.staff.length,24);
 for(const [i,p] of Object.entries(s.profiles))assertProfile(s,+i,p);
 const archive=S.capture({setup:true,seed:123,month:s.month,autoStart:false,rules:r});
 A.deepEqual(S.read(JSON.stringify(archive)).rules.recruits,r.recruits);
});
test('Recrutement sans plafond, redistribution, postes fermés, anciennes sauvegardes',()=>{
 const s=create();A(Q.valid(s));s.freeBudget=true;
 const r=structuredClone(s.rules);r.jobs[2].crew=[[0,0,1],[0,0,0]];A(Q.configure(s,r));
 const closed=()=>s.plan.every(row=>row[5]===Q.EMPTY);
 A(closed());
 const p=profile('Agent volontaire',2,'day',100);const i=Q.addAgent(s,p);A.notEqual(i,false);assertProfile(s,i,p);A(closed());A(Q.totals(s,i).hours>0);
 for(let n=0;n<40;n++)A.notEqual(Q.addAgent(s,profile('Agent '+n,2,'night',50),false),false);
 A.equal(s.staff.length,63);A(Q.valid(s));
 const departure=Q.removalPreview(s,[i]);A(departure);A(Q.valid(departure.game));A.equal(Q.nameOf(i,departure.game),p.name);
 const archive=S.capture({setup:false,game:s,tab:'month',day:s.day});A(S.read(JSON.stringify(archive)));
});
test('Service en cours: journée et paie inchangées, début demain, qualification double',()=>{
 const s=create();s.freeBudget=true;A(Q.launch(s,false));const today=s.plan[0].slice(),payroll=Q.forecast(s,0).payroll;
 const p=profile('Chef habilité APS',0,'night',100,true),i=Q.addAgent(s,p);
 A.notEqual(i,false);A.equal(s.joined[i],1);A.deepEqual(s.plan[0],today);A.equal(Q.forecast(s,0).payroll,payroll);
 assertProfile(s,i,p);A(Q.compatible(i,4,s,1));A(!Q.availableShift(i,4,s));
});
test('Validation refuse les profils et les affectations invalides, budget classique préservé',()=>{
 const s=create();s.cash=0;A.equal(Q.addAgent(s,profile('Test')),false);
 s.freeBudget=true;A.equal(Q.addAgent(s,profile('')),false);
 const i=Q.addAgent(s,profile('Test',2,'night'),false);A.notEqual(i,false);
 A.equal(Q.assign(s,0,4,i),false);
 s.plan[0][4]=i;A.equal(Q.valid(s),false);
});
