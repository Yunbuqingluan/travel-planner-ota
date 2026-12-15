(function(){
  // 四站部署根地址：默认与当前页面同源；独立域名部署时，在引入本文件前设置 window.TRAVEL_SITE_BASE
  var origin = (window.location && window.location.origin) || (location.protocol + '//' + location.host);
  var base = window.TRAVEL_SITE_BASE || origin;
  window.SITE_BASE = String(base).replace(/\/+$/, '');
  window.siteUrl = function(path){
    if (!path) return window.SITE_BASE + '/';
    if (/^https?:\/\//i.test(path)) return path;
    return window.SITE_BASE + (path.charAt(0) === '/' ? '' : '/') + path;
  };
})();
