(function(){
'use strict';
var TA=window.TravelAuth;
function uid(){return (TA&&TA.openid())||('guest-ota');}

var BASE='/ota/api';
function $(id){return document.getElementById(id);}
function esc(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});}
function api(p,o){var f=(TA&&TA.apiFetch)?TA.apiFetch:fetch;return f(BASE+p,o).then(function(r){return r.json();});}
function post(p,obj){return api(p,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}
function toast(t,ok){var e=$('toast');e.textContent=t;e.className='toast show '+(ok?'ok':'err');setTimeout(function(){e.className='toast';},2600);}
function load(){
var openid=uid();
api('/orders').then(function(j){
if(j.code==='NOT_LOGIN'){$('orders-body').innerHTML='<p class="muted">请先登录，再查看我的订单。</p>';return;}
var list=j.code==='SUCCESS'?j.data:[];
$('orders-body').innerHTML=list.length?list.map(function(o){
var cancelled=o.status==='CANCELLED';
return '<div class="order-row"><div style="flex:1"><strong>'+esc(o.productTitle)+'</strong>'+
'<div class="muted">'+(o.departDate?'出发 '+esc(o.departDate)+' · ':'')+(o.specs?esc(o.specs)+' · ':'')+'共 '+(o.qty||1)+' 份</div></div>'+
'<span style="color:var(--accent);font-weight:700">¥'+o.amount+'</span>'+
'<span class="badge" style="'+(cancelled?'color:#999':'color:var(--ok)')+'">'+(cancelled?'已取消':'预订成功')+'</span>'+
'<span class="muted">'+esc(o.bookedAt||'')+'</span>'+
(cancelled?'<span class="muted">—</span>':'<button class="btn ghost small cancel-btn" data-id="'+o.id+'">取消订单</button>')+'</div>';
}).join(''):'<p class="muted">暂无订单，<a href="index.html" style="color:var(--primary)">去看看产品</a></p>';
document.querySelectorAll('.cancel-btn').forEach(function(b){b.onclick=function(){
if(!confirm('确认取消该订单？库存将自动恢复。'))return;
b.disabled=true;
post('/orders',{openid:uid(),orderId:Number(b.getAttribute('data-id'))}).then(function(r){
toast(r.message,r.code==='SUCCESS');load();
});
};});
});}
load();
if(TA)TA.renderHeader();
})();
