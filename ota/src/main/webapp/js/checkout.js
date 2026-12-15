(function(){
'use strict';
var TA=window.TravelAuth;
var BASE='/ota/api';
function $(id){return document.getElementById(id);}
function esc(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});}
function toast(t,ok){var e=$('toast');e.textContent=t;e.className='toast show '+(ok?'ok':'err');setTimeout(function(){e.className='toast';},2600);}
function api(p,o){var f=(TA&&TA.apiFetch)?TA.apiFetch:fetch;return f(BASE+p,o).then(function(r){return r.json();});}
function post(p,obj){return api(p,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}
function pad(n){return n<10?'0'+n:''+n;}
function iso(d){return d.getFullYear()+'-'+pad(d.getMonth()+1)+'-'+pad(d.getDate());}
var q=new URLSearchParams(location.search);
var id=Number(q.get('id')||0);
var qty=Math.max(1,Number(q.get('qty')||1));
var promo=q.get('promo')||localStorage.getItem('m4_promo')||'';
api('/products').then(function(j){
var all=j.code==='SUCCESS'?j.data:[];
var p=all.filter(function(x){return x.id===id;})[0];
if(!p){$('checkout').innerHTML='<div class="empty">产品不存在 <a href="index.html">返回首页</a></div>';return;}
var maxQty=Math.max(1,Math.min(Number(p.stock)||1,20));qty=Math.min(qty,maxQty);
var specs=(p.specs||'标准规格').split('/').filter(Boolean);
var dates=[];var today=new Date();
for(var i=1;i<=7;i++){var d=new Date(today.getTime()+i*86400000);dates.push(iso(d));}
$('checkout').innerHTML=
'<div class="checkout-grid"><section class="panel"><h2>行程信息</h2>'+
'<div class="order-row"><span>产品</span><strong>'+esc(p.title)+'</strong></div>'+
'<div class="order-row"><span>'+(p.type==='FLIGHT'?'航班':'目的地')+'</span><span>'+(p.type==='FLIGHT'?esc(p.departureCity||'')+' → '+esc(p.arrivalCity||p.city||'')+' · '+esc(p.flightNo||'')+' '+esc(p.departTime||'')+'-'+esc(p.arriveTime||''):esc(p.city||''))+'</span></div>'+
'<div class="order-row"><span>单价</span><span>¥'+p.price+'</span></div>'+
'<div class="order-row"><span>数量</span><span><input id="ck-qty" class="ck-qty" type="number" min="1" max="'+maxQty+'" value="'+qty+'"> 份 · 库存 '+p.stock+'</span></div>'+
'<div class="order-row"><span>出发日期</span><select id="ck-date" class="ck-select">'+dates.map(function(d){return '<option value="'+d+'">'+d+'</option>';}).join('')+'</select></div>'+
'<div class="order-row"><span>规格</span><select id="ck-spec" class="ck-select">'+specs.map(function(s){return '<option>'+esc(s)+'</option>';}).join('')+'</select></div>'+
'<div class="order-row"><span>费用包含</span><span class="muted">'+esc(p.includeDesc||'详见产品说明')+'</span></div>'+
'<div class="order-row"><span>退改规则</span><span class="muted">'+esc(p.refundRule||'出行前可免费取消')+'</span></div>'+
'</section><aside class="panel"><h2>预订确认</h2>'+
'<div class="order-row"><span>商品小计</span><span id="ck-subtotal">¥0.00</span></div>'+
'<div class="order-row"><span>优惠码</span><span class="muted">'+esc(promo||'无')+'</span></div>'+
'<div class="order-row"><span>预计费用</span><strong id="ck-total" style="color:var(--accent);font-size:22px">¥0.00</strong></div>'+
'<p class="muted" style="margin:12px 0">本演示不含在线支付；提交后将锁定库存，可在「我的订单」中取消并恢复库存。</p>'+
'<button id="ck-submit" class="btn primary" style="width:100%">确认预订</button></aside></div>';
function refresh(){
var n=Math.max(1,Math.min(Number($('ck-qty').value||1),maxQty));
$('ck-qty').value=n;
var total=(Number(p.price)||0)*n;
$('ck-subtotal').textContent='¥'+total.toFixed(2);
$('ck-total').textContent='¥'+total.toFixed(2);
}
$('ck-qty').oninput=refresh;refresh();
$('ck-submit').onclick=function(){
if(TA&&!TA.isLogin()){toast('请先登录后再预订',false);return;}
var btn=$('ck-submit');btn.disabled=true;
var n=Math.max(1,Math.min(Number($('ck-qty').value||1),maxQty));
post('/book',{productId:id,qty:n,promoCode:promo,
  departDate:$('ck-date').value,specs:$('ck-spec').value}).then(function(r){
toast(r.message,r.code==='SUCCESS');
if(r.code==='SUCCESS')setTimeout(function(){window.location.href='orders.html';},1200);
else btn.disabled=false;
});
};
});
if(TA)TA.renderHeader();
})();
