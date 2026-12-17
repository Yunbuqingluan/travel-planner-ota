(function(){
'use strict';
var $=function(id){return document.getElementById(id);};
var esc=Portal.esc, api=Portal.api, post=Portal.post;
var isAdmin=false;
function load(){
  api('/media').then(function(j){
    if(j.code!=='SUCCESS'){Portal.toast(j.message,false);return;}
    var d=j.data,s=(d.summary||[])[0]||{};
    var cfg=d.config||{}; var rate=cfg.MEDIA_SHARE_RATE||'0.700';
    var cards=[['曝光',s.impressions||0],['点击',s.clicks||0],['平台广告收入 ¥',s.revenue||0],['应结媒体 ¥',s.settlement||0],['结算笔数',s.items||0]];
    $('summary').innerHTML=cards.map(function(x){return '<div class="stat-card"><div class="num">'+esc(x[1])+'</div><div class="label">'+esc(x[0])+'</div></div>';}).join('');
    var sites=d.summary||[];
    $('by-site').innerHTML=sites.length?('<table class="m4-table"><tr><th>站点</th><th>曝光</th><th>点击</th><th>平台收入</th><th>应结媒体('+pct(rate)+')</th><th>笔数</th></tr>'+
      sites.map(function(x){return '<tr><td>'+esc(String(x.site||'').toUpperCase())+'</td><td>'+x.impressions+'</td><td>'+x.clicks+'</td><td class="money">¥'+esc(x.revenue)+'</td><td class="money">¥'+esc(x.settlement)+'</td><td>'+x.items+'</td></tr>';}).join('')+'</table>'):'<p class="muted">暂无结算数据</p>';
    var rows=d.detail||[];
    var head='<tr><th>'+(isAdmin?'<input type="checkbox" id="ms-all">':'')+'</th><th>事件ID</th><th>站点</th><th>类型</th><th>平台单价</th><th>分成</th><th>应结</th><th>关联计划</th><th>结算状态</th><th>时间</th></tr>';
    $('detail').innerHTML=rows.length?('<table class="m4-table">'+head+
      rows.map(function(x){var settled=x.settleStatus==='SETTLED';return '<tr><td>'+(isAdmin?'<input type="checkbox" class="ms-id" value="'+x.id+'"'+(settled?' disabled':'')+'>':'')+'</td><td>'+x.eventId+'</td><td>'+esc(String(x.site||'').toUpperCase())+'</td><td>'+esc(x.eventType)+'</td><td>¥'+esc(x.unitPrice)+'</td><td>'+esc(x.shareRate)+'</td><td class="money">¥'+esc(x.amount)+'</td><td>'+esc(x.planTitle||'-')+'</td><td>'+(settled?'<span class="status-pill status-APPROVED">已结 '+esc(x.batchNo||'')+'</span>':'<span class="status-pill status-PENDING">待结</span>')+'</td><td>'+esc(String(x.createdAt||'').replace('T',' ').slice(0,19))+'</td></tr>';}).join('')+'</table>'):'<p class="muted">暂无结算流水</p>';
    if(isAdmin){
      var all=$('ms-all'); if(all) all.onclick=function(){document.querySelectorAll('.ms-id').forEach(function(c){if(!c.disabled)c.checked=all.checked;});};
    }
    if(isAdmin&&d.config){renderConfig(d.config,d.log||[]);}
  });
}
function pct(r){var n=Number(r);return (isFinite(n)?Math.round(n*100):70)+'%';}
function renderConfig(cfg,log){
  var rate=cfg.MEDIA_SHARE_RATE||'0.700', cycle=cfg.SETTLE_CYCLE||'MONTHLY';
  $('cfg-rate').value=rate; $('cfg-cycle').value=cycle;
  $('cfg-log').innerHTML=log.length?('<table class="m4-table"><tr><th>配置项</th><th>原值</th><th>新值</th><th>操作人</th><th>时间</th></tr>'+
    log.map(function(x){return '<tr><td>'+esc(x.configKey)+'</td><td>'+esc(x.oldValue||'-')+'</td><td>'+esc(x.newValue)+'</td><td>'+esc(x.updatedBy||'-')+'</td><td>'+esc(String(x.updatedAt||'').replace('T',' ').slice(0,19))+'</td></tr>';}).join('')+'</table>'):'<p class="muted">暂无变更记录</p>';
}
function saveConfig(){
  var rate=Number($('cfg-rate').value||0);
  if(!(rate>0&&rate<=1)){Portal.toast('分成比例需在 0-1 之间，如 0.7 表示 70%',false);return;}
  post('/media',{action:'config',configKey:'MEDIA_SHARE_RATE',configValue:String(rate)}).then(function(j){
    Portal.toast(j.message,j.code==='SUCCESS'); if(j.code==='SUCCESS')load();
  });
}
function saveCycle(){
  post('/media',{action:'config',configKey:'SETTLE_CYCLE',configValue:$('cfg-cycle').value}).then(function(j){
    Portal.toast(j.message,j.code==='SUCCESS'); if(j.code==='SUCCESS')load();
  });
}
function settle(){
  var ids=[]; document.querySelectorAll('.ms-id:checked').forEach(function(c){ids.push(c.value);});
  if(!ids.length){Portal.toast('请先勾选待结流水',false);return;}
  post('/media',{action:'settle',ids:ids.join(',')}).then(function(j){
    Portal.toast(j.message,j.code==='SUCCESS'); if(j.code==='SUCCESS')load();
  });
}
Portal.init({page:'media',roles:['WEBMASTER','ADMIN'],gateTitle:'媒体结算需登录后查看',
  gateDesc:'流量主查看本站曝光点击结算，营销方查看全站。',
  onReady:function(me){
    isAdmin=Portal.role()==='ADMIN';
    $('gate').hidden=true; $('media-body').hidden=false;
    $('media-title').textContent=isAdmin?'全站媒体结算':'我的媒体结算';
    $('media-desc').textContent=isAdmin?'营销方可查看全站结算、调整分成比例并批量结算。':'这里只统计你所属站点的曝光点击分成，不含其他站点。';
    $('media-scope').textContent=isAdmin?'营销方视角 · 全站':'媒体站视角 · 仅本站';
    $('media-note').textContent=isAdmin?'新增曝光点击会实时生成分成流水；历史流水按当前配置比例结算。':'分成规则：平台广告收入按站点分成给流量所在媒体站；每条流水可逐笔核对 ad_event。';
    $('btn-refresh').onclick=function(e){e.preventDefault();load();};
    if(isAdmin){
      $('admin-config').hidden=false;
      $('ms-settle-badge').hidden=false;
      $('btn-cfg-rate').onclick=saveConfig; $('btn-cfg-cycle').onclick=saveCycle; $('btn-ms-settle').onclick=function(e){e.preventDefault();settle();};
    }
    load();
  }
});
})();
