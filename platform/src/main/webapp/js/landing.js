(function(){
'use strict';
var $=function(id){return document.getElementById(id);};
var esc=Portal.esc, api=Portal.api;
function query(code){
  if(!code)return;
  api('/campaign?action=public&promo='+encodeURIComponent(code)).then(function(j){
    if(j.code!=='SUCCESS'){$('landing-result').innerHTML='<p class="muted">'+esc(j.message)+'</p>';return;}
    var d=j.data;
    localStorage.setItem('m4_promo',d.promoCode);
    var url=siteUrl('/'+(d.site==='ota'?'ota':d.site)+'/');
    $('landing-result').innerHTML='<div style="padding:18px;background:var(--primary-light);border-radius:12px">'+
      '<h2>'+esc(d.title)+'</h2><p style="margin-top:8px">推广码：<span class="promo-code">'+esc(d.promoCode)+'</span> · 状态：'+esc(d.status)+'</p>'+
      '<p>资源方：'+esc(d.supplier||'-')+' · 目的地：'+esc(d.destination||'-')+' · 投放站点：'+esc(d.site)+' · 广告位：'+esc(d.slot)+'</p>'+
      '<p class="muted" style="margin-top:8px">推广码已保存到本地，前往站点点击推荐或下单即可完成归因。</p>'+
      '<p style="margin-top:14px"><a class="btn primary small" href="'+url+'">前往 '+esc(d.site.toUpperCase())+' 站点 →</a></p></div>';
  });
}
Portal.init({page:'landing',onReady:function(){
  $('landing-query').onclick=function(){query($('landing-code').value.trim());};
  var p=new URLSearchParams(location.search).get('promo');
  if(p){$('landing-code').value=p;query(p);}
}});
})();
