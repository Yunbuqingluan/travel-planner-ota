(function(){
'use strict';
var $=function(id){return document.getElementById(id);};
var esc=Portal.esc, api=Portal.api;
function bar(n,max){var w=max>0?Math.max(3,Math.round(Number(n)/max*100)):0;return '<div class="bar-track"><div class="bar-fill" style="width:'+w+'%"></div></div>';}
function load(admin){
  api('/report').then(function(j){
    if(j.code!=='SUCCESS'){Portal.toast(j.message,false);return;}
    var d=j.data,s=d.summary;
    var cards=admin?[['全站计划',s.plans],['已通过',s.approved],['投放活动',s.campaigns],['投放事件',s.events],['归因事件',s.attributed],['广告收入 ¥',s.adRevenue],['归因佣金 ¥',s.attributedCommission]]
      :[['我的计划',s.plans],['已通过',s.approved],['我的活动',s.campaigns],['归因事件',s.attributed],['我的收入 ¥',s.adRevenue],['我的归因佣金 ¥',s.attributedCommission]];
    $('summary').innerHTML=cards.map(function(x){return '<div class="stat-card"><div class="num">'+esc(x[1])+'</div><div class="label">'+esc(x[0])+'</div></div>';}).join('');
    var plans=d.plans||[],maxPlan=1;
    plans.forEach(function(p){maxPlan=Math.max(maxPlan,Number(p.events));});
    $('by-plan').innerHTML=plans.length?('<table class="m4-table"><tr><th>计划</th>'+(admin?'<th>资源方</th>':'')+'<th>推广码</th><th>曝光/点击</th><th>趋势</th><th>广告收入</th><th>订单数</th><th>归因佣金</th></tr>'+
      plans.map(function(p){return '<tr><td>'+esc(p.title)+'<br><span class="status-pill status-'+esc(p.status)+'">'+esc(p.status)+'</span></td>'+(admin?'<td>'+esc(p.supplier||'-')+'</td>':'')+'<td><span class="promo-code">'+esc(p.promoCode||'-')+'</span></td><td>'+p.events+' / '+p.clicks+'</td><td>'+bar(p.events,maxPlan)+'</td><td class="money">¥'+esc(p.revenue)+'</td><td>'+p.orders+'</td><td class="money">¥'+esc(p.commission)+'</td></tr>';}).join('')+'</table>'):'<p class="muted">暂无计划数据</p>';
    var sites=d.sites||[],maxSite=1;
    sites.forEach(function(x){maxSite=Math.max(maxSite,Number(x.events));});
    $('by-site').innerHTML=sites.length?('<table class="m4-table"><tr><th>站点</th><th>事件数</th><th>点击</th><th>占比</th><th>收入</th></tr>'+
      sites.map(function(x){return '<tr><td>'+esc(x.site)+'</td><td>'+x.events+'</td><td>'+x.clicks+'</td><td>'+bar(x.events,maxSite)+'</td><td class="money">¥'+esc(x.revenue)+'</td></tr>';}).join('')+'</table>'):'<p class="muted">暂无投放数据</p>';
    var days=d.days||[],maxDay=1;
    days.forEach(function(x){maxDay=Math.max(maxDay,Number(x.events));});
    $('by-day').innerHTML=days.length?('<table class="m4-table"><tr><th>日期</th><th>事件数</th><th>点击</th><th>趋势</th><th>收入</th></tr>'+
      days.map(function(x){return '<tr><td>'+esc(x.day)+'</td><td>'+x.events+'</td><td>'+x.clicks+'</td><td>'+bar(x.events,maxDay)+'</td><td class="money">¥'+esc(x.revenue)+'</td></tr>';}).join('')+'</table>'):'<p class="muted">暂无按日数据</p>';
    var products=d.products||[];
    $('by-product').innerHTML=products.length?('<table class="m4-table"><tr><th>产品/内容</th><th>产品ID</th><th>曝光/点击</th><th>订单</th><th>广告收入</th><th>归因佣金</th></tr>'+
      products.map(function(x){return '<tr><td>'+esc(x.productTitle||'-')+'</td><td>'+esc(x.productId)+'</td><td>'+x.events+' / '+x.clicks+'</td><td>'+x.orders+'</td><td class="money">¥'+esc(x.revenue)+'</td><td class="money">¥'+esc(x.commission)+'</td></tr>';}).join('')+'</table>'):'<p class="muted">暂无产品维度数据（素材需绑定 ref_id 并产生归因事件）</p>';
  });
}
Portal.init({page:'report',roles:['SUPPLIER','ADMIN'],gateTitle:'效果报表需登录后查看',
  gateDesc:'资源方查看自己计划的归因效果，营销方查看全站报表。',
  onReady:function(me){
    var admin=Portal.role()==='ADMIN';
    $('gate').hidden=true; $('report-body').hidden=false;
    $('report-title').textContent=admin?'全站投放报表':'我的投放效果';
    $('report-desc').textContent=admin?'营销方可查看所有资源方的曝光、点击、收入与归因佣金。':'这里的数据全部来自你的分销计划，不包含其他资源方的数据。';
    $('report-scope').textContent=admin?'营销方视角 · 全站':'资源方视角 · 仅本人';
    $('report-note').textContent=admin?'当前为全站聚合视图，可按计划、站点与日期下钻。':'当前为个人聚合视图，已按资源方身份过滤计划、站点与日期数据。';
    $('btn-refresh').onclick=function(e){e.preventDefault();load(admin);};
    load(admin);
  }
});
})();
