(function(){
'use strict';
var BASE='/ota/api';
function $(id){return document.getElementById(id);}
function esc(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});}
function api(p,o){return fetch(BASE+p,o).then(function(r){return r.json();});}
function load(){
var openid=$('openid').value.trim();
api('/orders?openid='+encodeURIComponent(openid)).then(function(j){
var list=j.code==='SUCCESS'?j.data:[];
$('orders-body').innerHTML=list.length?list.map(function(o){
return '<div class="order-row"><span><strong>'+esc(o.productTitle)+'</strong></span><span style="color:var(--accent);font-weight:700">¥'+o.amount+'</span><span class="muted">'+esc(o.bookedAt||'')+'</span></div>';
}).join(''):'<p class="muted">暂无订单，<a href="index.html" style="color:var(--primary)">去看看产品</a></p>';
});}
$('openid').addEventListener('change',load);
load();
})();
