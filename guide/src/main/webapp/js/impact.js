(function(){
'use strict';
/* 媒体站资源方效果回溯：查看自己的素材在本站哪些文章/视频页曝光、落地页表现。
   数据由营销平台 /platform/api/impact 按登录资源方身份过滤后返回。 */
var $=function(id){return document.getElementById(id);};
var esc=function(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});};
var SITE='GUIDE';
function api(p){return TravelAuth.apiFetch('/platform'+p).then(function(r){return r.json();});}
function load(){
  var box=$('impact-body');
  api('/api/impact?site='+SITE).then(function(j){
    if(j.code!=='SUCCESS'){
      box.innerHTML='<div class="gate-card"><h2>🔒 '+esc(j.message||'需要资源方身份')+'</h2><p>请使用资源方账号（如 ota_supplier / supplier1）登录查看投放效果。</p></div>';
      return;
    }
    var d=j.data,s=d.summary||{};
    var cards=[['本站曝光',s.events],['点击',s.clicks],['覆盖内容页',s.contentCount],['推广成本 ¥',s.cost]];
    var head='<div class="stat-grid">'+cards.map(function(x){return '<div class="stat-card"><div class="num">'+esc(x[1])+'</div><div class="label">'+esc(x[0])+'</div></div>';}).join('')+'</div>';
    var byContent=d.byContent||[];
    var contentTable=byContent.length?('<table class="m4-table"><tr><th>站点</th><th>内容/产品ID</th><th>曝光/点击</th><th>成本</th><th>落地页</th></tr>'+
      byContent.map(function(x){return '<tr><td>'+esc(x.site)+'</td><td>#'+esc(x.contentId)+'</td><td>'+x.events+' / '+x.clicks+'</td><td class="money">¥'+esc(x.cost)+'</td><td>'+(x.landingUrl?'<a href="'+esc(x.landingUrl)+'">查看</a>':'-')+'</td></tr>';}).join('')+'</table>'):'<p class="muted">暂无本站内容页曝光，投放产生曝光后这里会显示具体文章/视频页。</p>';
    var detail=d.detail||[];
    var detailTable=detail.length?('<table class="m4-table"><tr><th>时间</th><th>计划</th><th>素材</th><th>类型</th><th>展示内容ID</th><th>推广码</th></tr>'+
      detail.map(function(x){return '<tr><td>'+esc(x.createdAt)+'</td><td>'+esc(x.planTitle||'-')+'</td><td>'+esc(x.materialTitle||'-')+'</td><td>'+esc(x.eventType)+'</td><td>'+(x.displayContentId?'#'+esc(x.displayContentId):'-')+'</td><td><span class="promo-code">'+esc(x.promoCode||'-')+'</span></td></tr>';}).join('')+'</table>'):'<p class="muted">暂无逐条曝光记录。</p>';
    box.innerHTML=head+
      '<div class="section-title">内容页曝光分布</div><div class="m4-wrap">'+contentTable+'</div>'+
      '<div class="section-title">逐条曝光明细</div><div class="m4-wrap">'+detailTable+'</div>';
  }).catch(function(){box.innerHTML='<p class="muted">加载失败，请稍后重试。</p>';});
}
document.addEventListener('DOMContentLoaded',function(){
  TravelAuth.renderHeader();
  $('btn-refresh') && ($('btn-refresh').onclick=function(e){e.preventDefault();load();});
  load();
});
})();
