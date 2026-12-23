const test=require('node:test');const assert=require('node:assert/strict');
const {sources,lessons}=require('../app/src/main/assets/curriculum.js');
test('Curriculum has unique IDs and valid source and answer references',()=>{
 assert.equal(lessons.length,16);assert.equal(new Set(lessons.map(x=>x.id)).size,16);
 const ids=new Set(sources.map(x=>x.id));
 for(const l of lessons){assert.ok(ids.has(l.source));assert.equal(l.options.length,4);assert.equal(new Set(l.options).size,4);assert.ok(Number.isInteger(l.correct)&&l.correct>=0&&l.correct<4);assert.ok(l.feedback&&l.practice)}
});
test('Every source has a secure URL, a design, a finding and limitations',()=>{
 for(const s of sources){assert.equal(new URL(s.url).protocol,'https:');assert.ok(s.design&&s.finding&&s.limit)}
});
