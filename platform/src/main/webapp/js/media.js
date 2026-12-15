(function(){
'use strict';
var $=function(id){return document.getElementById(id);};
var esc=Portal.esc, api=Portal.api;
function load(admin){
  api('/media').then(function(j){
    if(j.code!=='SUCCESS'){Portal.toast(j.message,false);return;}
    var d=j.data,s=(d.summary||[])[0]||{};
    var cards=[['曝光',s.impressions||0],['点击',s.clicks||0],['平台广告收入 ¥',s.revenue||0],['应结媒体 ¥',s.settlement||0],['结算笔数',s.items||0]];
    $('summary').innerHTML=cards.map(function(x){return '<div class="stat-card"><div class="num">'+esc(x[1])+'</div><div class="label">'+esc(x[0])+'</div></div>';}).join('');
    var sites=d.summary||[];
    $('by-site').innerHTML=sites.length?('<table class="m4-table"><tr><th>站点</th><th>曝光</th><th>点击</th><th>平台收入</th><th>应结媒体(70%)</th><th>笔数</th></tr>'+
      sites.map(function(x){return '<tr><td>'+esc(String(x.site||'').toUpperCase())+'</td><td>'+x.impressions+'</td><td>'+x.clicks+'</td><td class="money">¥'+esc(x.revenue)+'</td><td class="money">¥'+esc(x.settlement)+'</td><td>'+x.items+'</td></tr>';}).join('')+'</table>'):'<p class="muted">暂无结算数据</p>';
    var rows=d.detail||[];
    $('detail').innerHTML=rows.length?('<table class="m4-table"><tr><th>事件ID</th><th>站点</th><th>类型</th><th>平台单价</th><th>分成</th><th>应结</th><th>关联计划</th><th>时间</th></tr>'+
      rows.map(function(x){return '<tr><td>'+x.eventId+'</td><td>'+esc(String(x.site||'').toUpperCase())+'</td><td>'+esc(x.eventType)+'</td><td>¥'+esc(x.unitPrice)+'</td><td>'+esc(x.shareRate)+'</td><td class="money">¥'+esc(x.amount)+'</td><td>'+esc(x.planTitle||'-')+'</td><td>'+esc(String(x.createdAt||'').replace('T',' ').slice(0,19))+'</td></tr>';}).join('')+'</table>'):'<p class="muted">暂无结算流水</p>';
  });
}
Portal.init({page:'media',roles:['WEBMASTER','ADMIN'],gateTitle:'媒体结算需登录后查看',
  gateDesc:'流量主查看本站曝光点击结算，营销方查看全站。',
  onReady:function(me){
    var admin=Portal.role()==='ADMIN';
    $('gate').hidden=true; $('media-body').hidden=false;
    $('media-title').textContent=admin?'全站媒体结算':'我的媒体结算';
    $('media-desc').textContent=admin?'营销方可查看全站媒体站的曝光、点击与应结金额。':'这里只统计你所属站点的曝光点击分成，不含其他站点。';
    $('media-scope').textContent=admin?'营销方视角 · 全站':'媒体站视角 · 仅本站';
    $('media-note').textContent=admin?'全站聚合视图，可逐笔核对每条计费事件的分成。':'分成规则：平台广告收入的 70% 结算给流量所在媒体站；每条流水可逐笔核对 ad_event。';
    $('btn-refresh').onclick=function(e){e.preventDefault();load(admin);};
    load(admin);
  }
});
})();
