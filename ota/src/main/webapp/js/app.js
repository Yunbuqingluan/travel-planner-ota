(function(){
'use strict';
var TA=window.TravelAuth;
function uid(){return (TA&&TA.openid())||('guest-ota');}

var BASE='/ota/api';
function $(id){return document.getElementById(id);}
function esc(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});}
function toast(t,ok){var e=$('toast');e.textContent=t;e.className='toast show '+(ok?'ok':'err');setTimeout(function(){e.className='toast';},2600);}
function api(p,o){var f=(TA&&TA.apiFetch)?TA.apiFetch:fetch;return f(BASE+p,o).then(function(r){return r.json();});}
function post(p,obj){return api(p,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}
var ICON={'HOTEL':'🏨','TICKET':'🎫','AIRPORT':'🚗','FOOD':'🍜','TOUR':'🗺️'};
var TYPE={'HOTEL':'酒店','TICKET':'门票','AIRPORT':'接送机','FOOD':'美食','TOUR':'跟团游'};
var page=1,pageSize=8,lastCount=0;
function params(){
var p=new URLSearchParams();
var city=$('q-city')?$('q-city').value.trim():'';if(city)p.set('city',city);
var type=$('q-type')?$('q-type').value:'';if(type)p.set('type',type);
var min=$('q-min')?$('q-min').value:'';if(min)p.set('minPrice',min);
var max=$('q-max')?$('q-max').value:'';if(max)p.set('maxPrice',max);
var sort=$('q-sort')?$('q-sort').value:'';if(sort)p.set('sort',sort);
p.set('page',page);p.set('size',pageSize);return p;
}
function load(reset){
if(reset)page=1;
$('product-list').innerHTML='<div class="loading">加载中…</div>';
api('/products?'+params().toString()).then(function(j){
var list=j.code==='SUCCESS'?j.data:[];
lastCount=list.length;
if(!list.length){$('product-list').innerHTML='<div class="empty">暂无产品，试试调整筛选条件</div>';}
else $('product-list').innerHTML=list.map(function(p){
return '<article class="card"><div class="card-cover">'+window.coverHtml(p.coverUrl,ICON[p.type]||'🎒')+'<span class="ctag">'+(TYPE[p.type]||p.type)+'</span></div>'+
'<div class="card-body"><h3>'+esc(p.title)+'</h3><p class="summary">'+esc(p.city||'')+' · '+(p.departDate||'每日可订')+' · 库存 '+p.stock+'</p>'+
'<div class="card-foot"><span class="price"><small>¥</small>'+p.price+'</span>'+
'<button class="btn primary small detail-btn" data-id="'+p.id+'">详情</button><button class="btn ghost small fav-btn" data-id="'+p.id+'">☆</button></div></div></article>';
}).join('');
if($('page-info'))$('page-info').textContent='第 '+page+' 页';
if($('btn-prev'))$('btn-prev').disabled=page<=1;
if($('btn-next'))$('btn-next').disabled=lastCount<pageSize;
document.querySelectorAll('.detail-btn').forEach(function(b){b.onclick=function(){window.location.href='detail.html?id='+b.getAttribute('data-id');};});
if(window.Engagement)document.querySelectorAll('.fav-btn').forEach(function(b){b.onclick=function(){Engagement.toggle(Number(b.getAttribute('data-id')));};});
});}
function loadRec(){
var openid=uid();
api('/recommend').then(function(j){
var list=j.code==='SUCCESS'?j.data:[];
if(!$('rec-list'))return;
$('rec-list').innerHTML=list.length?list.slice(0,6).map(function(r){
var tag=r.site==='ota'?'OTA':(r.site==='guide'?'攻略':'Vlog');
return '<article class="card"><div class="card-cover" style="background:linear-gradient(135deg,#FF8F00,#FFB74D)">✨<span class="ctag">推荐</span></div>'+
'<div class="card-body"><h3>'+esc(r.title)+'</h3><p class="summary"><span class="tag">'+tag+'</span> '+esc(r.destination||'')+'</p>'+
'<div class="card-foot"><span class="muted">跨平台推荐</span><button class="btn primary small rec-click" data-id="'+r.id+'" data-site="'+esc(r.site)+'" data-ref="'+r.refId+'" data-promo="'+esc(r.promoCode||'')+'">查看详情</button></div></div></article>';
}).join(''):'<div class="empty">暂无推荐</div>';
document.querySelectorAll('.rec-click').forEach(function(b){b.onclick=function(){
if(TA&&!TA.isLogin()){toast('请先登录再查看推荐详情',false);return;}
var promo=b.getAttribute('data-promo')||'';if(promo)localStorage.setItem('m4_promo',promo);
post('/ad',{contentId:Number(b.getAttribute('data-id')),eventType:'CLICK',promoCode:promo}).then(function(r){
toast(r.message,r.code==='SUCCESS');
var site=b.getAttribute('data-site'),ref=b.getAttribute('data-ref');
if(site==='ota')window.location.href='detail.html?id='+ref+'&promo='+encodeURIComponent(promo);
else window.open(siteUrl('/'+site+'/?ref='+ref),'_blank');
});
};});
});}
function showOrders(){
var openid=uid();
api('/orders').then(function(j){
if(j.code==='NOT_LOGIN'){$('orders-body').innerHTML='<p class="muted">请先登录，再查看我的订单。</p>';return;}
var list=j.code==='SUCCESS'?j.data:[];
$('orders-body').innerHTML=list.length?list.map(function(o){
return '<div class="order-row"><span>'+esc(o.productTitle)+'</span><span>¥'+o.amount+'</span><span class="muted">'+esc(o.bookedAt||'')+'</span></div>';
}).join(''):'<p class="muted">暂无订单</p>';
$('orders').hidden=false;
});}
$('btn-search').onclick=function(){load(true);};
$('q-city').onkeydown=function(e){if(e.key==='Enter')load(true);};
$('btn-all').onclick=function(){$('q-city').value='';$('q-type').value='';$('q-min').value='';$('q-max').value='';$('q-sort').value='';load(true);};
if($('btn-prev'))$('btn-prev').onclick=function(){if(page>1){page--;load(false);}};
if($('btn-next'))$('btn-next').onclick=function(){if(lastCount>=pageSize){page++;load(false);}};
$('btn-orders').onclick=showOrders;
$('btn-close-orders').onclick=function(){$('orders').hidden=true;};
load(true);loadRec();
if(TA)TA.renderHeader();
})();
