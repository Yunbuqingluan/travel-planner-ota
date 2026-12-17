(function(){
'use strict';
var $=function(id){return document.getElementById(id);};
var esc=Portal.esc, api=Portal.api;
function stat(items){return items.map(function(x){return '<div class="stat-card"><div class="num">'+esc(x[1])+'</div><div class="label">'+esc(x[0])+'</div></div>';}).join('');}
function status(s){return '<span class="status-pill status-'+esc(s)+'">'+esc(s)+'</span>';}
function loadVisitor(){
  api('/profile?action=recommend&openid=visitor-home').then(function(j){
    var list=j.code==='SUCCESS'?j.data:[];
    $('public-recommends').innerHTML=list.length?('<div class="grid">'+list.map(function(r){
      var base=siteUrl('/'+(r.site==='ota'?'ota':r.site)+'/');
      return '<div class="feature-card"><div class="fi">'+(r.site==='ota'?'🎫':(r.site==='guide'?'🧭':'🎬'))+'</div>'+
        '<h3>'+esc(r.title)+'</h3><p>'+esc(r.destination||'热门目的地')+' · '+esc(r.site.toUpperCase())+'</p>'+
        '<p style="margin-top:10px"><a class="btn light small" href="'+base+'">前往浏览 →</a></p></div>';
    }).join('')+'</div>'):'<p class="muted">暂无推荐内容</p>';
  });
}
function loadSupplier(){
  api('/report?group=summary').then(function(j){
    if(j.code!=='SUCCESS')return;
    var s=j.data;
    $('supplier-stats').innerHTML=stat([['我的计划',s.plans],['已通过',s.approved],['我的活动',s.campaigns],['归因点击',s.attributed],['我的归因佣金 ¥',s.attributedCommission]]);
  });
  api('/audit').then(function(j){
    var list=j.code==='SUCCESS'?j.data:[];
    if(!list.length){$('supplier-plans').innerHTML='<p class="muted">还没有提交过分销计划，去「提交分销计划」开始吧。</p>';return;}
    $('supplier-plans').innerHTML='<div class="m4-wrap"><table class="m4-table"><tr><th>计划标题</th><th>目的地</th><th>预算上限/已用</th><th>状态</th><th>推广码</th><th>审核信息</th></tr>'+
      list.slice(0,8).map(function(a){return '<tr><td>'+esc(a.title)+'</td><td>'+esc(a.destination||'-')+'</td><td class="money">¥'+esc(a.budgetLimit||a.budget||0)+' / ¥'+esc(a.budgetUsed||0)+'</td><td>'+status(a.status)+'</td><td>'+(a.promoCode?'<span class="promo-code">'+esc(a.promoCode)+'</span>':'-')+'</td><td>'+(a.rejectReason?'驳回：'+esc(a.rejectReason):esc(a.reviewer||'-'))+'</td></tr>';}).join('')+'</table></div>';
  });
}
function loadAdmin(){
  api('/report?group=summary').then(function(j){
    if(j.code!=='SUCCESS')return;
    var s=j.data;
    $('admin-stats').innerHTML=stat([['全站计划',s.plans],['已通过',s.approved],['投放活动',s.campaigns],['投放事件',s.events],['广告收入 ¥',s.adRevenue],['归因佣金 ¥',s.attributedCommission]]);
  });
  api('/audit').then(function(j){
    var list=j.code==='SUCCESS'?j.data:[];
    var pending=list.filter(function(a){return a.status==='PENDING';});
    $('admin-pending').innerHTML=pending.length?('<div class="m4-wrap"><table class="m4-table"><tr><th>计划标题</th><th>资源方</th><th>目的地</th><th>状态</th></tr>'+
      pending.map(function(a){return '<tr><td>'+esc(a.title)+'</td><td>'+esc(a.supplier||'资源方'+a.supplierId)+'</td><td>'+esc(a.destination||'-')+'</td><td>'+status(a.status)+'</td></tr>';}).join('')+'</table></div>'):'<p class="muted">暂无待审核计划</p>';
  });
}
Portal.init({page:'index',onReady:function(me){
  var r=Portal.role();
  if(r==='VISITOR') loadVisitor();
  else if(r==='SUPPLIER') loadSupplier();
  else if(roleAdmin()) loadAdmin();
}});
function roleRole(){return Portal.role();}
function roleAdmin(){return Portal.role()==='ADMIN';}
})();
