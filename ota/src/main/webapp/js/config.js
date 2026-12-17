(function(){
  // 本站部署根地址：默认与当前页面同源。统一登录要求四站同源；独立域名需另做 SSO，不能用本配置直接替代
  var origin = (window.location && window.location.origin) || (location.protocol + '//' + location.host);
  var base = window.TRAVEL_SITE_BASE || origin;
  window.SITE_BASE = String(base).replace(/\/+$/, '');
  window.siteUrl = function(path){
    if (!path) return window.SITE_BASE + '/';
    if (/^https?:\/\//i.test(path)) return path;
    return window.SITE_BASE + (path.charAt(0) === '/' ? '' : '/') + path;
  };
  // 封面图片：图片加载失败时露出底层 emoji 兜底
  window.coverHtml = function(url, fallback){
    var src = url ? window.siteUrl(url) : '';
    return '<span class="cover-fallback">' + (fallback || '🎒') + '</span>' +
      (src ? '<img class="cover-img" src="' + src + '" alt="" loading="lazy" onerror="this.style.display=\'none\'">' : '');
  };

  // P0-B：跨站匿名访客身份（四站同源，localStorage 共享）。
  // 游客无需登录也能把搜索行为写入平台画像，从而让"搜三亚机票→看攻略出亚龙湾"对游客成立。
  window.anonVisitId = function(){
    var k='travel_anon_visit_id', v='';
    try{ v=localStorage.getItem(k)||''; }catch(e){}
    if(!v){ v='anon_'+Date.now().toString(36)+'_'+Math.random().toString(36).slice(2,10); try{localStorage.setItem(k,v);}catch(e){} }
    return v;
  };
})();
