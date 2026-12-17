(function(){
'use strict';
var TA=window.TravelAuth;
var BASE='/ota/api';
function $(id){return document.getElementById(id);}
function isHome(){return !!$('type-sections');}
function esc(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});}
function toast(t,ok){var e=$('toast');e.textContent=t;e.className='toast show '+(ok?'ok':'err');setTimeout(function(){e.className='toast';},2600);}
function api(p,o){var f=(TA&&TA.apiFetch)?TA.apiFetch:fetch;return f(BASE+p,o).then(function(r){return r.json();});}
function post(p,obj){return api(p,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}
var ICON={'HOTEL':'🏨','TICKET':'🎫','AIRPORT':'🚗','FOOD':'🍜','TOUR':'🗺️','FLIGHT':'✈️'};
var TYPE={'HOTEL':'酒店','TICKET':'门票','AIRPORT':'接送机','FOOD':'美食','TOUR':'跟团游','FLIGHT':'机票'};
var TYPE_ORDER=[['FLIGHT','✈️'],['HOTEL','🏨'],['TICKET','🎫'],['FOOD','🍜'],['TOUR','🗺️'],['AIRPORT','🚗']];
var page=1,pageSize=8,lastCount=0;
var allProducts=[],focusDest='',recDest='';
function lastSearch(){try{return localStorage.getItem('travel_last_search_dest')||'';}catch(e){return '';}}
function limitOf(){var el=$('product-list');return el?parseInt(el.getAttribute('data-limit')||'0',10):0;}
function params(){
var p=new URLSearchParams();
var city=$('q-city')?$('q-city').value.trim():'';if(city)p.set('city',city);
var type=$('q-type')?$('q-type').value:'';if(type)p.set('type',type);
var min=$('q-min')?$('q-min').value:'';if(min)p.set('minPrice',min);
var max=$('q-max')?$('q-max').value:'';if(max)p.set('maxPrice',max);
var sort=$('q-sort')?$('q-sort').value:'';if(sort)p.set('sort',sort);
p.set('page',page);p.set('size',isHome()?100:(limitOf()>0?100:pageSize));
return p;
}
function cardHtml(p){
var sub=p.type==='FLIGHT'?esc(p.departureCity||'')+' → '+esc(p.arrivalCity||p.city||'')+' · '+esc(p.flightNo||'')+' '+esc(p.departTime||'')+'-'+esc(p.arriveTime||''):esc(p.city||'')+' · '+(p.departDate||'每日可订');
return '<article class="card"><div class="card-cover">'+window.coverHtml(p.coverUrl,ICON[p.type]||'🎒')+'<span class="ctag">'+(TYPE[p.type]||p.type)+'</span></div>'+
'<div class="card-body"><h3>'+esc(p.title)+'</h3><p class="summary">'+sub+' · 库存 '+p.stock+'</p>'+
'<div class="card-foot"><span class="price"><small>¥</small>'+p.price+'</span>'+
'<button class="btn primary small detail-btn" data-id="'+p.id+'">详情</button><button class="btn ghost small fav-btn" data-id="'+p.id+'">☆ 收藏</button></div></div></article>';
}
function bindCards(root){
root.querySelectorAll('.detail-btn').forEach(function(b){b.onclick=function(){window.location.href='detail.html?id='+b.getAttribute('data-id');};});
if(window.Engagement)root.querySelectorAll('.fav-btn').forEach(function(b){b.onclick=function(){Engagement.toggle(Number(b.getAttribute('data-id')));};});
}
function sortByFocus(list){
if(!focusDest)return list.slice();
return list.slice().sort(function(a,b){return ((b.city||'')===focusDest)-((a.city||'')===focusDest);});
}
function renderHome(list){
var box=$('type-sections');if(!box)return;
var html='';
TYPE_ORDER.forEach(function(t){
var key=t[0],arr=list.filter(function(p){return p.type===key;});
var show=sortByFocus(arr).slice(0,4);
html+='<section class="type-block"><div class="section-title">'+t[1]+' '+TYPE[key]+' <span class="badge">共 '+arr.length+' 条 · 优先 '+esc(focusDest||'热门')+'</span>'+
'<a class="btn small light" style="float:right" href="all.html?type='+key+'">查看全部'+TYPE[key]+' →</a></div>'+
'<div class="grid">'+ (show.length?show.map(cardHtml).join(''):'<div class="empty">暂无'+TYPE[key]+'，去「全部产品」看看</div>') +'</div></section>';
});
box.innerHTML=html;
bindCards(box);
}
function renderProducts(list,limit){
var sortVal=$('q-sort')?$('q-sort').value:'';
var view=(limit>0||!sortVal)?sortByFocus(list):list.slice();
if(limit>0)view=view.slice(0,limit);
var box=$('product-list');
box.innerHTML=view.length?view.map(cardHtml).join(''):'<div class="empty">暂无产品，试试调整筛选条件</div>';
bindCards(box);
}
function load(reset){
if(reset)page=1;
var box=isHome()?$('type-sections'):$('product-list');
box.innerHTML='<div class="loading">加载中…</div>';
api('/products?'+params().toString()).then(function(j){
var list=j.code==='SUCCESS'?j.data:[];
allProducts=list;lastCount=list.length;
if($('product-count'))$('product-count').textContent=list.length;
if(isHome())renderHome(list);else renderProducts(list,limitOf());
if($('page-info'))$('page-info').textContent='第 '+page+' 页';
if($('btn-prev'))$('btn-prev').disabled=page<=1;
if($('btn-next'))$('btn-next').disabled=lastCount<pageSize;
});}
function reportSearch(){
var city=$('q-city')?$('q-city').value.trim():'';
if(city)localStorage.setItem('travel_last_search_dest',city);
return post('/track',{site:'ota',eventType:'SEARCH',destination:city,refId:0,anonId:window.anonVisitId?window.anonVisitId():''}).catch(function(){return null;});
}
function doSearch(){
if(!isHome()){load(true);return;}
var city=$('q-city')?$('q-city').value.trim():'';
var type=$('q-type')?$('q-type').value:'';
if(type){window.location.href='all.html'+(city?'?city='+encodeURIComponent(city)+'&type='+encodeURIComponent(type):'?type='+encodeURIComponent(type));return;}
if(city)focusDest=city;
load(true);
reportSearch().then(function(){loadRec();});
}
function loadRec(){
api('/recommend?anonId='+encodeURIComponent(window.anonVisitId?window.anonVisitId():'')).then(function(j){
var list=j.code==='SUCCESS'?j.data:[];
recDest=list.length?(list[0].destination||''):'';
focusDest=lastSearch()||recDest;
var reason=$('rec-reason');
if(reason)reason.textContent=focusDest?('其他网站精选 · 因你最近关注 '+focusDest):'其他网站精选 · 跨站行为画像';
if($('rec-list')){
$('rec-list').innerHTML=list.length?list.slice(0,4).map(function(r){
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
}
if(isHome()&&allProducts.length)renderHome(allProducts);
});}
function showOrders(){
api('/orders').then(function(j){
if(j.code==='NOT_LOGIN'){$('orders-body').innerHTML='<p class="muted">请先登录，再查看我的订单。</p>';return;}
var list=j.code==='SUCCESS'?j.data:[];
$('orders-body').innerHTML=list.length?list.map(function(o){
return '<div class="order-row"><span>'+esc(o.productTitle)+'</span><span>¥'+o.amount+'</span><span class="muted">'+esc(o.bookedAt||'')+'</span></div>';
}).join(''):'<p class="muted">暂无订单</p>';
$('orders').hidden=false;
});}
if($('btn-search'))$('btn-search').onclick=function(){doSearch();};
if($('q-city'))$('q-city').onkeydown=function(e){if(e.key==='Enter')doSearch();};
if($('btn-all'))$('btn-all').onclick=function(){$('q-city').value='';$('q-type').value='';$('q-min').value='';$('q-max').value='';$('q-sort').value='';load(true);};
if($('btn-prev'))$('btn-prev').onclick=function(){if(page>1){page--;load(false);}};
if($('btn-next'))$('btn-next').onclick=function(){if(lastCount>=pageSize){page++;load(false);}};
if($('btn-close-orders'))$('btn-close-orders').onclick=function(){$('orders').hidden=true;};
try{var q=new URLSearchParams(location.search);if($('q-city')&&q.get('city'))$('q-city').value=q.get('city');if($('q-type')&&q.get('type'))$('q-type').value=q.get('type');if(q.get('dest')&&$('q-city'))$('q-city').value=q.get('dest');}catch(e){}
focusDest=lastSearch();
load(true);loadRec();
if(TA)TA.renderHeader();
})();
