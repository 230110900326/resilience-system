import{K as o,C as s,ax as a,aA as i}from"./index-BRuk8zoF.js";import{q as u,v as c,z as d}from"./vendor-vue-wYMwcgEl.js";const r={prefix:Math.floor(Math.random()*1e4),current:0},I=Symbol("elIdInjection"),p=()=>u()?c(I,r):r,l=n=>{const e=p();!o&&e===r&&s("IdInjection",`Looks like you are using server rendering, you must provide a id provider to ensure the hydration process to be succeed
usage: app.provide(ID_INJECTION_KEY, {
  prefix: number,
  current: number,
})`);const t=a();return i(()=>d(n)||`${t.value}-id-${e.prefix}-${e.current++}`)};export{p as a,l as u};
