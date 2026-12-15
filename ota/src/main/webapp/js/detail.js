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
var ICON={'HOTEL':'🏨','TICKET':'🎫','AIRPORT':'🚗','FOOD':'🍜','TOUR':'🗺️','FLIGHT':'✈️'};
var TYPE={'HOTEL':'酒店','TICKET':'门票','AIRPORT':'接送机','FOOD':'美食','TOUR':'跟团游','FLIGHT':'机票'};
var id=Number(new URLSearchParams(location.search).get('id')||0);
api('/products').then(function(j){
var all=j.code==='SUCCESS'?j.data:[];
var p=all.filter(function(x){return x.id===id;})[0];
if(!p){$('detail').innerHTML='<div class="empty">产品不存在 <a href="index.html">返回首页</a></div>';return;}
var flightInfo=p.type==='FLIGHT'?'<li>航班号：'+esc(p.flightNo||'待定')+' · '+esc(p.departureCity||'')+' '+esc(p.departTime||'')+' 起飞 → '+esc(p.arrivalCity||'')+' '+esc(p.arriveTime||'')+' 到达</li>':'';
$('detail').innerHTML=
'<div class="detail-cover">'+window.coverHtml(p.coverUrl,ICON[p.type]||'🎒')+'</div>'+
'<div class="detail-info"><span class="tag">'+(TYPE[p.type]||p.type||'产品')+'</span><h2>'+esc(p.title)+'</h2>'+
'<p class="detail-desc">'+(p.type==='FLIGHT'?'航线：'+esc(p.departureCity||'')+' → '+esc(p.arrivalCity||p.city||''):'目的地：'+esc(p.city||''))+' · 剩余库存 '+p.stock+' 份 · 可选规格：'+esc(p.specs||'多种规格')+'</p>'+
'<div class="price"><small>¥</small>'+p.price+'</div>'+
'<ul class="feature-list"><li>出发日期：'+esc(p.departDate||'每日可订')+'</li>'+flightInfo+'<li>费用包含：'+esc(p.includeDesc||'详见套餐说明')+'</li><li>退改规则：'+esc(p.refundRule||'出行前可免费取消')+'</li></ul>'+
'<div class="qty-picker"><label for="qty">购买数量</label><input id="qty" class="ck-qty" type="number" min="1" max="'+Math.max(1,p.stock)+'" value="1"><span class="muted">库存 '+p.stock+' 份</span></div>'+
'<button id="btn-book" class="btn primary" '+(p.stock<=0?'disabled':'')+'>'+(p.stock<=0?'已售罄':'立即预订')+'</button><button id="btn-fav" class="btn ghost">☆ 收藏</button></div>';
if(window.Engagement){Engagement.track(id);$('btn-fav').onclick=function(){Engagement.toggle(id);};}
$('btn-book').onclick=function(){
var promo=new URLSearchParams(location.search).get('promo')||localStorage.getItem('m4_promo')||'';
var qty=Math.max(1,Math.min(Number($('qty').value||1),Math.max(1,p.stock)));
window.location.href='checkout.html?id='+id+'&qty='+qty+'&promo='+encodeURIComponent(promo);
};
});
if(TA)TA.renderHeader();
})();
