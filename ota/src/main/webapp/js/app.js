(function(){
'use strict';
var BASE='/ota/api';
function $(id){return document.getElementById(id);}
function esc(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});}
function toast(t,ok){var e=$('toast');e.textContent=t;e.className='toast show '+(ok?'ok':'err');setTimeout(function(){e.className='toast';},2600);}
function api(p,o){return fetch(BASE+p,o).then(function(r){return r.json();});}
function post(p,obj){return api(p,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}
var ICON={'HOTEL':'🏨','TICKET':'🎫','AIRPORT':'🚗','FOOD':'🍜','TOUR':'🗺️'};
var TYPE={'HOTEL':'酒店','TICKET':'门票','AIRPORT':'接送机','FOOD':'美食','TOUR':'跟团游'};
function load(city){
$('product-list').innerHTML='<div class="loading">加载中…</div>';
api('/products'+(city?'?city='+encodeURIComponent(city):'')).then(function(j){
var list=j.code==='SUCCESS'?j.data:[];
if(!list.length){$('product-list').innerHTML='<div class="empty">暂无产品，换个目的地试试</div>';return;}
$('product-list').innerHTML=list.map(function(p){
return '<article class="card"><div class="card-cover">'+(ICON[p.type]||'🎒')+'<span class="ctag">'+(TYPE[p.type]||p.type)+'</span></div>'+
'<div class="card-body"><h3>'+esc(p.title)+'</h3><p class="summary">'+esc(p.city||'')+' · 库存 '+p.stock+'</p>'+
'<div class="card-foot"><span class="price"><small>¥</small>'+p.price+'</span>'+
'<button class="btn primary small detail-btn" data-id="'+p.id+'">详情</button></div></div></article>';
}).join('');
document.querySelectorAll('.detail-btn').forEach(function(b){b.onclick=function(){window.location.href='detail.html?id='+b.getAttribute('data-id');};});
});}
function loadRec(){
var openid=$('openid').value.trim();
api('/recommend?openid='+encodeURIComponent(openid)).then(function(j){
var list=j.code==='SUCCESS'?j.data:[];
if(!$('rec-list'))return;
$('rec-list').innerHTML=list.length?list.slice(0,6).map(function(r){
var tag=r.site==='ota'?'OTA':(r.site==='guide'?'攻略':'Vlog');
return '<article class="card"><div class="card-cover" style="background:linear-gradient(135deg,#FF8F00,#FFB74D)">✨<span class="ctag">推荐</span></div>'+
'<div class="card-body"><h3>'+esc(r.title)+'</h3><p class="summary"><span class="tag">'+tag+'</span> '+esc(r.destination||'')+'</p>'+
'<div class="card-foot"><span class="muted">跨平台推荐</span><button class="btn primary small rec-click" data-id="'+r.id+'" data-site="'+esc(r.site)+'" data-ref="'+r.refId+'">查看并计费</button></div></div></article>';
}).join(''):'<div class="empty">暂无推荐</div>';
document.querySelectorAll('.rec-click').forEach(function(b){b.onclick=function(){
var oid=$('openid').value.trim();
post('/ad',{openid:oid,contentId:Number(b.getAttribute('data-id')),eventType:'CLICK'}).then(function(r){
toast(r.message,r.code==='SUCCESS');
var site=b.getAttribute('data-site'),ref=b.getAttribute('data-ref');
if(site==='ota')window.location.href='detail.html?id='+ref;
else window.open('http://localhost:8080/'+site+'/?ref='+ref,'_blank');
});
};});
});}
function showOrders(){
var openid=$('openid').value.trim();
api('/orders?openid='+encodeURIComponent(openid)).then(function(j){
var list=j.code==='SUCCESS'?j.data:[];
$('orders-body').innerHTML=list.length?list.map(function(o){
return '<div class="order-row"><span>'+esc(o.productTitle)+'</span><span>¥'+o.amount+'</span><span class="muted">'+esc(o.bookedAt||'')+'</span></div>';
}).join(''):'<p class="muted">暂无订单</p>';
$('orders').hidden=false;
});}
$('btn-search').onclick=function(){load($('q-city').value.trim());};
$('q-city').onkeydown=function(e){if(e.key==='Enter')load($('q-city').value.trim());};
$('btn-all').onclick=function(){$('q-city').value='';load('');};
$('btn-orders').onclick=showOrders;
$('btn-close-orders').onclick=function(){$('orders').hidden=true;};
load('');loadRec();
})();
