(function(){
'use strict';
var BASE='/ota/api';
function $(id){return document.getElementById(id);}
function esc(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});}
function toast(t,ok){var e=$('toast');e.textContent=t;e.className='toast show '+(ok?'ok':'err');setTimeout(function(){e.className='toast';},2600);}
function api(p,o){return fetch(BASE+p,o).then(function(r){return r.json();});}
function post(p,obj){return api(p,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}
var ICON={'HOTEL':'🏨','TICKET':'🎫','AIRPORT':'🚗','FOOD':'🍜','TOUR':'🗺️'};
var id=Number(new URLSearchParams(location.search).get('id')||0);
api('/products').then(function(j){
var all=j.code==='SUCCESS'?j.data:[];
var p=all.filter(function(x){return x.id===id;})[0];
if(!p){$('detail').innerHTML='<div class="empty">产品不存在 <a href="index.html">返回首页</a></div>';return;}
$('detail').innerHTML=
'<div class="detail-cover">'+(ICON[p.type]||'🎒')+'</div>'+
'<div class="detail-info"><span class="tag">'+(p.type||'产品')+'</span><h2>'+esc(p.title)+'</h2>'+
'<p class="detail-desc">目的地：'+esc(p.city||'')+' · 剩余库存 '+p.stock+' 份</p>'+
'<div class="price"><small>¥</small>'+p.price+'</div>'+
'<ul class="feature-list"><li>官方正品保障，放心预订</li><li>支持在线预订，即时确认</li><li>下单后自动结算分销佣金（演示）</li></ul>'+
'<button id="btn-book" class="btn primary" '+(p.stock<=0?'disabled':'')+'>'+(p.stock<=0?'已售罄':'立即预订')+'</button></div>';
$('btn-book').onclick=function(){
post('/book',{openid:$('openid').value.trim(),productId:id,qty:1}).then(function(j){
toast(j.message,j.code==='SUCCESS');
if(j.code==='SUCCESS')setTimeout(function(){window.location.href='orders.html';},1200);
});
};
});
})();
