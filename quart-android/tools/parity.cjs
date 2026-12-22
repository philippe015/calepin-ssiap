const assert=require('node:assert/strict');
const path=require('node:path');
const dir=path.resolve(__dirname,'../app/build/generated/gameAssets/gestion');
require(path.join(dir,'rust-totals.js'));assert.ok(globalThis.QuartRust,'Rust WASM not loaded');
const Q=require(path.join(dir,'direction.js'));
let count=0;
for(let seed=1;seed<=20;seed++){
  for(const month of ['2027-01','2027-02','2028-02']){
    const s=Q.prepare(seed,month,Q.defaults({}));
    for(const g of [s,Q.create(seed,month)]){
      assert.deepEqual(Q.bulkTotals(g),g.energy.map((_,i)=>Q.totals(g,i)));count++;
    }
    Q.buildMonth(s);assert.deepEqual(Q.bulkTotals(s),s.energy.map((_,i)=>Q.totals(s,i)));count++;
  }
}
console.log(count+' comparaisons Rust/JavaScript réussies');
