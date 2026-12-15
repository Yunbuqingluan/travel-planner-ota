(function(){
'use strict';
/* 统一账号中心客户端：调用营销平台 /platform/api/auth，token+openid 存 localStorage。
   四站同源部署时 localStorage 按 origin 共享，一处登录四站通用。 */
var PLATFORM_BASE=(window.TRAVEL_PLATFORM_BASE||window.SITE_BASE||location.origin);
var AUTH_API=String(PLATFORM_BASE).replace(/\/+$/,'')+'/platform/api/auth';
var KEY='travel_auth';
function read(){try{return JSON.parse(localStorage.getItem(KEY)||'null');}catch(e){return null;}}
function save(u){if(u)localStorage.setItem(KEY,JSON.stringify(u));else localStorage.removeItem(KEY);}
function req(path,obj,method){
  var opt={method:method||'GET'};
  if(obj){opt.headers={'Content-Type':'application/json'};opt.body=JSON.stringify(obj);}
  return fetch(AUTH_API+path,opt).then(function(r){return r.json();});
}
function toast(t,ok){
  var e=document.getElementById('toast');
  if(!e){e=document.createElement('div');e.id='toast';e.className='toast';document.body.appendChild(e);}
  e.textContent=t||'';e.className='toast show '+(ok?'ok':'err');
  setTimeout(function(){e.className='toast';},2600);
}
/* 登录统一用居中遮罩弹窗：移除页面底部的静态表单，任意页面右上角按钮都能打开 */
function ensurePanel(){
  var old=document.getElementById('auth-panel');
  if(old && old.getAttribute('data-modal')==='1') return old;
  if(old && old.parentNode) old.parentNode.removeChild(old);
  var p=document.createElement('div');
  p.id='auth-panel';p.className='login-mask';p.setAttribute('data-modal','1');p.hidden=true;
  p.innerHTML='<div class="login-box">'+
    '<h3>登录 / 注册</h3>'+
    '<form id="auth-form">'+
      '<input name="username" placeholder="用户名" autocomplete="username" required>'+
      '<input name="password" type="password" placeholder="密码" autocomplete="current-password" required>'+
      '<select name="action"><option value="login">登录已有账号</option><option value="register">注册游客账号</option></select>'+
      '<button class="btn primary" type="submit">提交</button>'+
    '</form>'+
    '<div class="hint">统一账号 · 一处注册四站通用<br>测试账号 tourist01 ~ tourist20 / tourist123</div>'+
    '<button type="button" class="btn small" id="auth-close">关闭</button>'+
  '</div>';
  document.body.appendChild(p);
  return p;
}
var Auth={
  current:read,
  openid:function(){var u=read();return u&&u.openid?u.openid:'';},
  isLogin:function(){var u=read();return !!(u&&u.token);},
  verify:function(){
    var u=read();if(!u||!u.token)return Promise.resolve(null);
    return req('?action=verify',{token:u.token},'POST').then(function(j){
      if(j.code==='SUCCESS'){var n=j.data;n.token=u.token;save(n);return n;}
      save(null);return null;
    }).catch(function(){return null;});
  },
  login:function(username,password){
    return req('?action=login',{username:username,password:password},'POST').then(function(j){
      if(j.code==='SUCCESS')save(j.data);return j;
    });
  },
  register:function(username,password,role){
    return req('?action=register',{username:username,password:password,role:role||'TOURIST'},'POST');
  },
  logout:function(){
    var u=read();if(u&&u.token)req('?action=logout',{token:u.token},'POST');
    save(null);
  },
  renderHeader:function(opt){
    opt=opt||{};
    var panel=ensurePanel();
    var who=document.getElementById('who');
    var btnLogin=document.getElementById('btn-login-toggle');
    var btnLogout=document.getElementById('btn-logout');
    var form=document.getElementById('auth-form');
    function paint(u){
      if(who){
        var r=(u&&u.role)||'';
        var tag=r==='SITE_ADMIN'?' · 站点管理员':r==='SITE_SUPPLIER'?' · 站点资源方':r==='ADMIN'?' · 营销方':r==='SUPPLIER'?' · 分销资源方':'';
        who.textContent=(u&&u.username)?u.username+tag:'未登录';
      }
      if(btnLogout)btnLogout.hidden=!(u&&u.username);
      if(btnLogin)btnLogin.hidden=!!(u&&u.username);
    }
    function close(){panel.hidden=true;}
    paint(read());
    Auth.verify().then(function(u){paint(u);if(opt.onChange)opt.onChange(u);});
    if(btnLogin)btnLogin.onclick=function(){panel.hidden=false;};
    var closeBtn=document.getElementById('auth-close');
    if(closeBtn)closeBtn.onclick=close;
    panel.onclick=function(e){if(e.target===panel)close();};
    if(btnLogout)btnLogout.onclick=function(){Auth.logout();paint(null);if(opt.onChange)opt.onChange(null);location.reload();};
    if(form)form.onsubmit=function(e){
      e.preventDefault();
      var f=e.target;
      var username=((f.elements['username']||{}).value||'').trim();
      var password=(f.elements['password']||{}).value||'';
      var action=(f.elements['action']||{}).value||'login';
      var op=action==='register'?Auth.register(username,password,'TOURIST'):Auth.login(username,password);
      op.then(function(j){
        toast(j.message,j.code==='SUCCESS');
        if(opt.toast)opt.toast(j.message,j.code==='SUCCESS');
        if(j.code==='SUCCESS'&&action==='register'){f.elements['action'].value='login';return;}
        if(j.code==='SUCCESS'&&action==='login'){
          close();paint(read());if(opt.onChange)opt.onChange(read());
          location.reload();
        }
      }).catch(function(){toast('网络错误，请稍后重试',false);});
    };
  },
  /* 业务请求统一走这里：自动附带平台签发的 Bearer token */
  apiFetch:function(url,opt){
    opt=opt||{};
    var headers=new Headers(opt.headers||{});
    var u=read();
    if(u&&u.token)headers.set('Authorization','Bearer '+u.token);
    var o={};for(var k in opt)if(Object.prototype.hasOwnProperty.call(opt,k))o[k]=opt[k];
    o.headers=headers;
    return fetch(url,o);
  }
};
window.TravelAuth=Auth;
})();
