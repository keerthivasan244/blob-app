<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>@@TITLE@@</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Fredoka:wght@500;600;700&family=Nunito:wght@500;600;700;800&display=swap">
<style>
body{margin:0;font-family:'Nunito',system-ui,sans-serif;color:#1F1B4D}
a{color:#5B4BD6}a:hover{color:#4535B8}
.hot{position:absolute;border:0;padding:0;margin:0;background:transparent;border-radius:14px;cursor:pointer}
.hot:hover{background:rgba(255,255,255,0.18);box-shadow:0 0 0 2px rgba(255,255,255,0.7)}
.hot:focus-visible{outline:3px solid #5B4BD6;outline-offset:1px}
.floor{position:absolute;left:0;top:0;width:390px;height:844px}
.enterUp{animation:fromTop .8s cubic-bezier(.45,0,.2,1) both}
.enterDown{animation:fromBottom .8s cubic-bezier(.45,0,.2,1) both}
.leaveDown{animation:toBottom .8s cubic-bezier(.45,0,.2,1) both;pointer-events:none}
.leaveUp{animation:toTop .8s cubic-bezier(.45,0,.2,1) both;pointer-events:none}
@keyframes fromTop{from{transform:translateY(-100%)}to{transform:translateY(0)}}
@keyframes fromBottom{from{transform:translateY(100%)}to{transform:translateY(0)}}
@keyframes toBottom{from{transform:translateY(0)}to{transform:translateY(100%)}}
@keyframes toTop{from{transform:translateY(0)}to{transform:translateY(-100%)}}
@keyframes bob{0%,100%{transform:translateY(0)}50%{transform:translateY(-5px)}}
.bob{animation:bob 2.6s ease-in-out infinite}
@keyframes twinkle{0%,100%{opacity:1}50%{opacity:0.25}}
.tw{animation:twinkle 1.6s ease-in-out infinite}
.tw2{animation:twinkle 2.2s ease-in-out .5s infinite}
.tw3{animation:twinkle 1.9s ease-in-out 1s infinite}
@keyframes pulse{0%,100%{opacity:0.45}50%{opacity:1}}
.pulse{animation:pulse 2s ease-in-out infinite}
@keyframes glint{0%{transform:translateX(-40px) skewX(-20deg)}60%,100%{transform:translateX(140px) skewX(-20deg)}}
.glint{position:absolute;top:0;left:0;width:18px;height:100%;background:linear-gradient(90deg,rgba(255,255,255,0),rgba(255,255,255,0.95),rgba(255,255,255,0));animation:glint 2.6s ease-in-out infinite}
@keyframes drift{from{transform:translateX(0)}to{transform:translateX(150px)}}
.drift1{animation:drift 40s linear -8s infinite}.drift2{animation:drift 55s linear -30s infinite}
.drift3{animation:drift 24s linear -5s infinite}.drift4{animation:drift 30s linear -18s infinite}
@keyframes fly{0%{transform:translate(0,0)}50%{transform:translate(70px,-6px)}100%{transform:translate(140px,2px)}}
.fly{animation:fly 16s linear infinite}
@keyframes sway{from{transform:rotate(-1.5deg)}to{transform:rotate(1.5deg)}}
@keyframes swayHard{from{transform:rotate(-2deg)}to{transform:rotate(7deg)}}
.sway{transform-box:fill-box;transform-origin:50% 100%;animation:sway 3.5s ease-in-out infinite alternate}
.swayHard{transform-box:fill-box;transform-origin:50% 100%;animation:swayHard 1.4s ease-in-out infinite alternate}
@keyframes rain{from{transform:translate(0,0)}to{transform:translate(-6px,20px)}}
.rainfall{animation:rain .35s linear infinite}
@keyframes slide{0%{transform:translateY(0);opacity:0}15%{opacity:.9}100%{transform:translateY(40px);opacity:0}}
.slide1{animation:slide 3.2s ease-in infinite}.slide2{animation:slide 4.1s ease-in 1.2s infinite}.slide3{animation:slide 3.6s ease-in 2.1s infinite}
@keyframes flash{0%,86%,100%{opacity:0}87%{opacity:1}88%{opacity:.1}90%{opacity:.85}92%{opacity:0}}
.flash{opacity:0;animation:flash 7s linear infinite}
@keyframes roomFlash{0%,86%,100%{opacity:0}87%{opacity:.32}88%{opacity:.04}90%{opacity:.26}92%{opacity:0}}
.roomFlash{opacity:0;animation:roomFlash 7s linear infinite}
@keyframes shake{0%,93%,100%{transform:translate(0,0)}94%{transform:translate(1.5px,-1px)}95%{transform:translate(-2px,1px)}96%{transform:translate(1.5px,1px)}97%{transform:translate(-1px,-1px)}98%{transform:translate(.5px,0)}}
.shake{animation:shake 7s linear infinite}
@keyframes tick{from{transform:rotate(0)}to{transform:rotate(360deg)}}
.tick{transform-origin:285px 196px;animation:tick 60s steps(60) infinite}
@keyframes doorOpen{0%{transform:scaleX(1)}100%{transform:scaleX(-0.32)}}
.doorOpen{transform-box:fill-box;transform-origin:0% 50%;animation:doorOpen .65s cubic-bezier(.3,.7,.3,1) .3s both}
@keyframes shackle{to{transform:translateY(-6px)}}
.shackleUp{animation:shackle .25s ease-out both}
@keyframes wiggle{0%,100%{transform:scale(1,1)}20%{transform:scale(1.08,.92)}40%{transform:scale(.94,1.06)}60%{transform:scale(1.05,.95)}80%{transform:scale(.98,1.02)}}
.wiggle{transform-box:fill-box;transform-origin:50% 100%;animation:wiggle .7s ease-in-out infinite}
@keyframes burst{0%{transform:scale(0);opacity:0}30%{transform:scale(1.2);opacity:1}70%{transform:scale(.9);opacity:1}100%{transform:scale(0) rotate(60deg);opacity:0}}
.burst0{transform-box:fill-box;transform-origin:center;animation:burst 1.1s ease-out infinite}
.burst1{transform-box:fill-box;transform-origin:center;animation:burst 1.1s ease-out .35s infinite}
.burst2{transform-box:fill-box;transform-origin:center;animation:burst 1.1s ease-out .7s infinite}
@keyframes floatUp{0%{transform:translateY(0) scale(.6);opacity:0}20%{opacity:1}100%{transform:translateY(-36px) scale(1.1);opacity:0}}
.float0{transform-box:fill-box;transform-origin:center;animation:floatUp 1.6s ease-out infinite}
.float1{transform-box:fill-box;transform-origin:center;animation:floatUp 1.6s ease-out .55s infinite}
.float2{transform-box:fill-box;transform-origin:center;animation:floatUp 1.6s ease-out 1.1s infinite}
@media (prefers-reduced-motion: reduce){.bob,.tw,.tw2,.tw3,.pulse,.glint,.enterUp,.enterDown,.leaveUp,.leaveDown,.drift1,.drift2,.drift3,.drift4,.fly,.sway,.swayHard,.rainfall,.slide1,.slide2,.slide3,.shake,.tick,.wiggle,.float0,.float1,.float2{animation:none}.flash,.roomFlash{animation:none;opacity:0}}
</style>
</helmet>
<div style="width:390px;height:844px;position:relative;overflow:hidden;background:#3B2F6E">
  <!-- shared paints -->
  <svg width="0" height="0" style="position:absolute" aria-hidden="true">
    <defs>
      <pattern id="wpG" width="28" height="28" patternUnits="userSpaceOnUse"><rect width="28" height="28" fill="#F3EEFF"/><rect x="0" width="9" height="28" fill="#ECE4FF"/><circle cx="19" cy="9" r="1.7" fill="#D3C6FB"/><circle cx="16" cy="12" r="1.7" fill="#D3C6FB"/><circle cx="22" cy="12" r="1.7" fill="#D3C6FB"/><circle cx="19" cy="15" r="1.7" fill="#D3C6FB"/><circle cx="19" cy="12" r="1.5" fill="#FFC6D6"/></pattern>
      <pattern id="wpSun" width="28" height="28" patternUnits="userSpaceOnUse"><rect width="28" height="28" fill="#FFF7E2"/><rect x="0" width="9" height="28" fill="#FFEEC4"/><circle cx="19" cy="12" r="3" fill="#F8D98A"/><circle cx="19" cy="12" r="1.3" fill="#FFFFFF"/></pattern>
      <pattern id="wpB" width="24" height="24" patternUnits="userSpaceOnUse"><rect width="24" height="24" fill="#FFF1EC"/><path d="M12 6l3 6-3 6-3-6z" fill="#FFE0D5"/><circle cx="0" cy="0" r="1.6" fill="#F9C9B8"/><circle cx="24" cy="24" r="1.6" fill="#F9C9B8"/><circle cx="0" cy="24" r="1.6" fill="#F9C9B8"/><circle cx="24" cy="0" r="1.6" fill="#F9C9B8"/></pattern>
      <linearGradient id="ceil" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#E6DFFB"/><stop offset="1" stop-color="#FBF9FF"/></linearGradient>
      <linearGradient id="shadeL" gradientUnits="userSpaceOnUse" x1="80" y1="0" x2="0" y2="0"><stop offset="0" stop-color="#2A1F5C" stop-opacity="0.04"/><stop offset="1" stop-color="#2A1F5C" stop-opacity="0.2"/></linearGradient>
      <linearGradient id="shadeR" gradientUnits="userSpaceOnUse" x1="310" y1="0" x2="390" y2="0"><stop offset="0" stop-color="#2A1F5C" stop-opacity="0.04"/><stop offset="1" stop-color="#2A1F5C" stop-opacity="0.2"/></linearGradient>
      <linearGradient id="floorShade" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#4A2A12" stop-opacity="0.28"/><stop offset="0.45" stop-color="#4A2A12" stop-opacity="0.06"/><stop offset="1" stop-color="#FFFFFF" stop-opacity="0.08"/></linearGradient>
      <linearGradient id="skyDay" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#8FCFFF"/><stop offset="1" stop-color="#FFE7D1"/></linearGradient>
      <linearGradient id="skyNight" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#1D1C52"/><stop offset="1" stop-color="#4A3F8F"/></linearGradient>
      <linearGradient id="skyRain" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#8F99B5"/><stop offset="1" stop-color="#C9CFDD"/></linearGradient>
      <linearGradient id="skyStorm" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#3D4163"/><stop offset="1" stop-color="#6E7393"/></linearGradient>
      <linearGradient id="woodTop" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#C98A5E"/><stop offset="1" stop-color="#E2A77A"/></linearGradient>
      <linearGradient id="tuft" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#F3E6FF"/><stop offset="1" stop-color="#E4D2FA"/></linearGradient>
      <radialGradient id="pillowG" cx="45%" cy="40%" r="65%"><stop offset="0" stop-color="#FFFFFF"/><stop offset="0.7" stop-color="#F7F4FF"/><stop offset="1" stop-color="#E5DDF7"/></radialGradient>
      <linearGradient id="quiltTop" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFB596"/><stop offset="1" stop-color="#FFC6AA"/></linearGradient>
      <linearGradient id="quiltFront" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFA07C"/><stop offset="1" stop-color="#F48A64"/></linearGradient>
      <linearGradient id="curtain" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="#F27AA0"/><stop offset="0.35" stop-color="#FFA9C2"/><stop offset="0.7" stop-color="#F58DAE"/><stop offset="1" stop-color="#FFB8CC"/></linearGradient>
      <linearGradient id="curtainB" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="#7FBFA0"/><stop offset="0.35" stop-color="#A8DDC2"/><stop offset="0.7" stop-color="#8FCBAE"/><stop offset="1" stop-color="#B8E6CF"/></linearGradient>
      <linearGradient id="woodH" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#E2A77A"/><stop offset="1" stop-color="#C4835A"/></linearGradient>
      <linearGradient id="woodV" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="#B9774D"/><stop offset="1" stop-color="#D4935F"/></linearGradient>
      <linearGradient id="woodV2" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#E0A275"/><stop offset="1" stop-color="#C98A5E"/></linearGradient>
      <linearGradient id="mirror" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#FFFFFF"/><stop offset="0.5" stop-color="#DCE9FF"/><stop offset="1" stop-color="#C9D6F5"/></linearGradient>
      <linearGradient id="fridgeG" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="#A9DCC6"/><stop offset="1" stop-color="#C9EEDD"/></linearGradient>
      <linearGradient id="metal" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="#8FA3D6"/><stop offset="0.5" stop-color="#B9C8EE"/><stop offset="1" stop-color="#97AADB"/></linearGradient>
      <linearGradient id="stairSide" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFFFFF"/><stop offset="1" stop-color="#E5DCFA"/></linearGradient>
      <linearGradient id="stairwell" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#6E5BC9"/><stop offset="1" stop-color="#A897F0"/></linearGradient>
      <linearGradient id="holeGrad" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#2B2140"/><stop offset="1" stop-color="#5A4632"/></linearGradient>
      <linearGradient id="gold" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#FFE38A"/><stop offset="0.5" stop-color="#FFC43D"/><stop offset="1" stop-color="#E59A12"/></linearGradient>
      <linearGradient id="quilt" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFC2A4"/><stop offset="1" stop-color="#FF9F7A"/></linearGradient>
      <radialGradient id="glow" cx="50%" cy="50%" r="50%"><stop offset="0" stop-color="#FFE38A" stop-opacity="0.95"/><stop offset="1" stop-color="#FFE38A" stop-opacity="0"/></radialGradient>
      <radialGradient id="jarGlow" cx="50%" cy="50%" r="50%"><stop offset="0" stop-color="#FFF2A8" stop-opacity="1"/><stop offset="1" stop-color="#FFD54A" stop-opacity="0"/></radialGradient>
      <radialGradient id="rug" cx="50%" cy="45%" r="60%"><stop offset="0" stop-color="#EEE8FF"/><stop offset="1" stop-color="#D9CFFB"/></radialGradient>
      <radialGradient id="rugB" cx="50%" cy="45%" r="60%"><stop offset="0" stop-color="#FFEDE4"/><stop offset="1" stop-color="#FFD4C2"/></radialGradient>
      <radialGradient id="body" cx="35%" cy="30%" r="80%"><stop offset="0" stop-color="{{col.light}}"/><stop offset="1" stop-color="{{col.main}}"/></radialGradient>
      <radialGradient id="piggy" cx="40%" cy="35%" r="70%"><stop offset="0" stop-color="#FFD3E0"/><stop offset="1" stop-color="#F59AB8"/></radialGradient>
    </defs>
  </svg>

  <!-- ===================== GROUND FLOOR ===================== -->
  <sc-if value="{{ground}}" hint-placeholder-val="{{ @@GROUND_DEFAULT@@ }}">
  <div class="{{groundAnim}}" style="position:absolute;left:0;top:0;width:390px;height:844px">
    <svg width="390" height="844" viewBox="0 0 390 844" role="img" class="{{shake}}" aria-label="Inside Mochi's house, ground floor: stairs up on the left, a curtained window, a shelf, a desk with a lamp and a piggy bank, a fridge on the right wall and a rug" style="position:absolute;left:0;top:0">
      <sc-if value="{{wallSunny}}" hint-placeholder-val="{{ false }}">@@WALLS_SUN@@</sc-if>
      <sc-if value="{{wallPlain}}" hint-placeholder-val="{{ true }}">@@WALLS_G@@</sc-if>
      @@CROWN@@
      @@WAINSCOT@@
      @@BASEBOARD@@
      @@SHADE@@
      @@FLOOR@@

      <!-- fairy lights (bought in the shop) -->
      <sc-if value="{{hasLights}}" hint-placeholder-val="{{ false }}">
        <path d="M84 134Q112 152 140 136T196 136T252 136T306 134" fill="none" stroke="#5E5A80" stroke-width="1.5"/>
        <g class="tw"><circle cx="98" cy="143" r="4" fill="#FFD66B"/><circle cx="154" cy="141" r="4" fill="#7FD3A6"/><circle cx="210" cy="141" r="4" fill="#FF8FB1"/><circle cx="266" cy="141" r="4" fill="#8FCFFF"/></g>
        <g class="tw2"><circle cx="126" cy="146" r="4" fill="#FF8FB1"/><circle cx="182" cy="145" r="4" fill="#FFD66B"/><circle cx="238" cy="145" r="4" fill="#B9ABF7"/><circle cx="292" cy="139" r="4" fill="#FFD66B"/></g>
      </sc-if>

      <!-- stairs up (tap to go upstairs) -->
      @@STAIRWELL@@
      @@STAIRS_UP@@
      <path d="M68 716L132 532" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="10"/>

      <!-- window: the live view outside (moves; rains and storms with your weather) -->
      <rect x="146" y="148" width="104" height="146" rx="5" fill="#FFFFFF" stroke="#D9CCF7" stroke-width="2"/><rect x="153" y="155" width="90" height="132" fill="#E6DEFA"/><clipPath id="winG"><rect x="155.5" y="165.5" width="84.6" height="121.5"/></clipPath><g clip-path="url(#winG)"><sc-if value="{{wSun}}" hint-placeholder-val="{{ true }}"><rect x="155.5" y="165.5" width="84.6" height="121.5" fill="url(#skyDay)"/><circle class="pulse" cx="218.1" cy="189.8" r="16.9" fill="#FFE9A8" opacity="0.5"/><circle cx="218.1" cy="189.8" r="8.5" fill="#FFD66B"/></sc-if><sc-if value="{{wRain}}" hint-placeholder-val="{{ false }}"><rect x="155.5" y="165.5" width="84.6" height="121.5" fill="url(#skyRain)"/></sc-if><sc-if value="{{wStorm}}" hint-placeholder-val="{{ false }}"><rect x="155.5" y="165.5" width="84.6" height="121.5" fill="url(#skyStorm)"/><rect class="flash" x="155.5" y="165.5" width="84.6" height="121.5" fill="#E9E6FF"/><path class="flash" d="M186.0 165.5 l-6 31.6 h7 l-9 36.4 l16 -43.7 h-7 l6 -24.3z" fill="#FFF6C8"/></sc-if><sc-if value="{{wNight}}" hint-placeholder-val="{{ false }}"><rect x="155.5" y="165.5" width="84.6" height="121.5" fill="url(#skyNight)"/><circle cx="216.4" cy="189.8" r="8.5" fill="#FFF4CC"/><circle cx="220.6" cy="187.3" r="7.6" fill="#26245E"/><g class="tw" fill="#FFFFFF"><circle cx="167.3" cy="180.1" r="1.4"/><circle cx="189.3" cy="201.9" r="1.1"/></g><g class="tw2" fill="#FFFFFF"><circle cx="180.9" cy="177.7" r="1"/><circle cx="202.0" cy="216.5" r="1.3"/></g></sc-if><sc-if value="{{wSun}}" hint-placeholder-val="{{ true }}"><g class="drift1"><g opacity="0.95" fill="#FFFFFF"><ellipse cx="145.5" cy="201.9" rx="14.8" ry="6.3"/><circle cx="139.2" cy="197.7" r="6.3"/><circle cx="149.7" cy="195.6" r="7.9"/></g></g><g class="drift2"><g opacity="0.85" fill="#FFFFFF"><ellipse cx="115.5" cy="183.7" rx="10.8" ry="4.6"/><circle cx="110.9" cy="180.6" r="4.6"/><circle cx="118.6" cy="179.1" r="5.8"/></g></g><g class="fly"><path d="M135.5 214.1q3-3 6 0q3-3 6 0" stroke="#4E4A70" stroke-width="1.4" fill="none" stroke-linecap="round"/></g></sc-if><sc-if value="{{wet}}" hint-placeholder-val="{{ false }}"><g class="drift3"><g opacity="0.95" fill="#8E96B0"><ellipse cx="135.5" cy="184.9" rx="16.9" ry="7.3"/><circle cx="128.2" cy="180.1" r="7.3"/><circle cx="140.3" cy="177.7" r="9.1"/></g></g><g class="drift4"><g opacity="0.9" fill="#A6ADC4"><ellipse cx="105.5" cy="201.9" rx="13.9" ry="6.0"/><circle cx="99.5" cy="198.0" r="6.0"/><circle cx="109.5" cy="196.0" r="7.5"/></g></g><g class="drift1"><g opacity="0.9" fill="#7D85A0"><ellipse cx="180.9" cy="175.2" rx="15.8" ry="6.8"/><circle cx="174.1" cy="170.7" r="6.8"/><circle cx="185.4" cy="168.5" r="8.5"/></g></g></sc-if><sc-if value="{{wNight}}" hint-placeholder-val="{{ false }}"><g class="drift2"><g opacity="0.8" fill="#4A4690"><ellipse cx="125.5" cy="208.0" rx="13.2" ry="5.6"/><circle cx="119.9" cy="204.3" r="5.6"/><circle cx="129.3" cy="202.4" r="7.0"/></g></g></sc-if><path d="M155.5 253.0C176.7 243.3 197.8 246.9 208.0 251.8S231.6 244.5 240.1 249.3V287.0H155.5Z" fill="{{hillFar}}"/><path d="M155.5 265.1C180.9 255.4 206.3 260.3 240.1 257.8V287.0H155.5Z" fill="{{hillNear}}"/><g class="{{swayClass}}"><path d="M174.3 256.6h3l-0.6 -17.5h-1.8z" fill="#7A5134"/><ellipse cx="175.8" cy="232.5" rx="8.5" ry="13.2" fill="{{treeCol}}"/><ellipse cx="172.4" cy="229.4" rx="4.2" ry="7.0" fill="#FFFFFF" opacity="0.12"/></g><sc-if value="{{wet}}" hint-placeholder-val="{{ false }}"><g class="rainfall"><path d="M141.5 125.5l-2.4 8 M145.0 145.5l-2.4 8 M141.5 165.5l-2.4 8 M145.0 185.5l-2.4 8 M141.5 205.5l-2.4 8 M145.0 225.5l-2.4 8 M141.5 245.5l-2.4 8 M145.0 265.5l-2.4 8 M141.5 285.5l-2.4 8 M148.5 125.5l-2.4 8 M152.0 145.5l-2.4 8 M148.5 165.5l-2.4 8 M152.0 185.5l-2.4 8 M148.5 205.5l-2.4 8 M152.0 225.5l-2.4 8 M148.5 245.5l-2.4 8 M152.0 265.5l-2.4 8 M148.5 285.5l-2.4 8 M155.5 125.5l-2.4 8 M159.0 145.5l-2.4 8 M155.5 165.5l-2.4 8 M159.0 185.5l-2.4 8 M155.5 205.5l-2.4 8 M159.0 225.5l-2.4 8 M155.5 245.5l-2.4 8 M159.0 265.5l-2.4 8 M155.5 285.5l-2.4 8 M162.5 125.5l-2.4 8 M166.0 145.5l-2.4 8 M162.5 165.5l-2.4 8 M166.0 185.5l-2.4 8 M162.5 205.5l-2.4 8 M166.0 225.5l-2.4 8 M162.5 245.5l-2.4 8 M166.0 265.5l-2.4 8 M162.5 285.5l-2.4 8 M169.5 125.5l-2.4 8 M173.0 145.5l-2.4 8 M169.5 165.5l-2.4 8 M173.0 185.5l-2.4 8 M169.5 205.5l-2.4 8 M173.0 225.5l-2.4 8 M169.5 245.5l-2.4 8 M173.0 265.5l-2.4 8 M169.5 285.5l-2.4 8 M176.5 125.5l-2.4 8 M180.0 145.5l-2.4 8 M176.5 165.5l-2.4 8 M180.0 185.5l-2.4 8 M176.5 205.5l-2.4 8 M180.0 225.5l-2.4 8 M176.5 245.5l-2.4 8 M180.0 265.5l-2.4 8 M176.5 285.5l-2.4 8 M183.5 125.5l-2.4 8 M187.0 145.5l-2.4 8 M183.5 165.5l-2.4 8 M187.0 185.5l-2.4 8 M183.5 205.5l-2.4 8 M187.0 225.5l-2.4 8 M183.5 245.5l-2.4 8 M187.0 265.5l-2.4 8 M183.5 285.5l-2.4 8 M190.5 125.5l-2.4 8 M194.0 145.5l-2.4 8 M190.5 165.5l-2.4 8 M194.0 185.5l-2.4 8 M190.5 205.5l-2.4 8 M194.0 225.5l-2.4 8 M190.5 245.5l-2.4 8 M194.0 265.5l-2.4 8 M190.5 285.5l-2.4 8 M197.5 125.5l-2.4 8 M201.0 145.5l-2.4 8 M197.5 165.5l-2.4 8 M201.0 185.5l-2.4 8 M197.5 205.5l-2.4 8 M201.0 225.5l-2.4 8 M197.5 245.5l-2.4 8 M201.0 265.5l-2.4 8 M197.5 285.5l-2.4 8 M204.5 125.5l-2.4 8 M208.0 145.5l-2.4 8 M204.5 165.5l-2.4 8 M208.0 185.5l-2.4 8 M204.5 205.5l-2.4 8 M208.0 225.5l-2.4 8 M204.5 245.5l-2.4 8 M208.0 265.5l-2.4 8 M204.5 285.5l-2.4 8 M211.5 125.5l-2.4 8 M215.0 145.5l-2.4 8 M211.5 165.5l-2.4 8 M215.0 185.5l-2.4 8 M211.5 205.5l-2.4 8 M215.0 225.5l-2.4 8 M211.5 245.5l-2.4 8 M215.0 265.5l-2.4 8 M211.5 285.5l-2.4 8 M218.5 125.5l-2.4 8 M222.0 145.5l-2.4 8 M218.5 165.5l-2.4 8 M222.0 185.5l-2.4 8 M218.5 205.5l-2.4 8 M222.0 225.5l-2.4 8 M218.5 245.5l-2.4 8 M222.0 265.5l-2.4 8 M218.5 285.5l-2.4 8 M225.5 125.5l-2.4 8 M229.0 145.5l-2.4 8 M225.5 165.5l-2.4 8 M229.0 185.5l-2.4 8 M225.5 205.5l-2.4 8 M229.0 225.5l-2.4 8 M225.5 245.5l-2.4 8 M229.0 265.5l-2.4 8 M225.5 285.5l-2.4 8 M232.5 125.5l-2.4 8 M236.0 145.5l-2.4 8 M232.5 165.5l-2.4 8 M236.0 185.5l-2.4 8 M232.5 205.5l-2.4 8 M236.0 225.5l-2.4 8 M232.5 245.5l-2.4 8 M236.0 265.5l-2.4 8 M232.5 285.5l-2.4 8 M239.5 125.5l-2.4 8 M243.0 145.5l-2.4 8 M239.5 165.5l-2.4 8 M243.0 185.5l-2.4 8 M239.5 205.5l-2.4 8 M243.0 225.5l-2.4 8 M239.5 245.5l-2.4 8 M243.0 265.5l-2.4 8 M239.5 285.5l-2.4 8 M246.5 125.5l-2.4 8 M250.0 145.5l-2.4 8 M246.5 165.5l-2.4 8 M250.0 185.5l-2.4 8 M246.5 205.5l-2.4 8 M250.0 225.5l-2.4 8 M246.5 245.5l-2.4 8 M250.0 265.5l-2.4 8 M246.5 285.5l-2.4 8 M253.5 125.5l-2.4 8 M257.0 145.5l-2.4 8 M253.5 165.5l-2.4 8 M257.0 185.5l-2.4 8 M253.5 205.5l-2.4 8 M257.0 225.5l-2.4 8 M253.5 245.5l-2.4 8 M257.0 265.5l-2.4 8 M253.5 285.5l-2.4 8" stroke="#DDE6FF" stroke-opacity="0.75" stroke-width="1.1" stroke-linecap="round"/></g><g fill="#EAF0FF" opacity="0.8"><ellipse class="slide1" cx="172.4" cy="189.8" rx="1.6" ry="2.2"/><ellipse class="slide2" cx="211.3" cy="180.1" rx="1.4" ry="2"/><ellipse class="slide3" cx="193.6" cy="226.2" rx="1.5" ry="2.1"/><circle cx="224.9" cy="238.4" r="1.2"/><circle cx="165.7" cy="250.6" r="1"/></g></sc-if></g><path d="M162.3 232.3L191.0 167.5h8.5L165.7 253.0z" fill="#FFFFFF" opacity="0.14"/><polygon points="153,155 155.5,165.5 155.5,287 153,287" fill="#EDE6FC"/><polygon points="243,155 240.1,165.5 240.1,287 243,287" fill="#E2D9F7"/><polygon points="153,155 243,155 240.1,165.5 155.5,165.5" fill="#D8CDF3"/><path d="M197.8 165.5V287M155.5 223.8H240.1" stroke="#FFFFFF" stroke-width="4.5"/><path d="M200.0 165.5V287M155.5 226.0H240.1" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="1.2"/><rect x="138" y="288" width="120" height="8" rx="2" fill="#FFFFFF" stroke="#D9CCF7" stroke-width="1.5"/><rect x="140" y="296" width="116" height="3" fill="#F1ECFD"/><path d="M142 300h112" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="4"/><path d="M128 142H268" stroke="#A86A43" stroke-width="4" stroke-linecap="round"/><circle cx="127" cy="142" r="4.5" fill="#8A5634"/><circle cx="269" cy="142" r="4.5" fill="#8A5634"/><path d="M132 144H156C154 204 160 254 152 266C150 284 154 298 158 318H134C136 264 130 204 132 144Z" fill="url(#curtain)"/><path d="M139.2 146C140.7 204 137.7 264 140.2 316" stroke="#E2648C" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><path d="M146.9 146C148.4 204 145.4 264 147.9 316" stroke="#E2648C" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><circle cx="135.6" cy="143" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="144.0" cy="143" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="152.4" cy="143" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><path d="M264 144H240C242 204 236 254 244 266C246 284 242 298 238 318H262C260 264 266 204 264 144Z" fill="url(#curtain)"/><path d="M247.2 146C248.7 204 245.7 264 248.2 316" stroke="#E2648C" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><path d="M254.9 146C256.4 204 253.4 264 255.9 316" stroke="#E2648C" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><circle cx="243.6" cy="143" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="252.0" cy="143" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="260.4" cy="143" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/>
      <!-- wall clock -->
      <circle cx="285" cy="196" r="17" fill="#FFFFFF" stroke="#A86A43" stroke-width="3"/><circle cx="286" cy="198" r="17" fill="none" stroke="#3B2A6B" stroke-opacity="0.1" stroke-width="2"/><path d="M285 181v3" transform="rotate(0 285 196)" stroke="#5E5A80" stroke-width="1.8"/><path d="M285 181v3" transform="rotate(30 285 196)" stroke="#5E5A80" stroke-width="1"/><path d="M285 181v3" transform="rotate(60 285 196)" stroke="#5E5A80" stroke-width="1"/><path d="M285 181v3" transform="rotate(90 285 196)" stroke="#5E5A80" stroke-width="1.8"/><path d="M285 181v3" transform="rotate(120 285 196)" stroke="#5E5A80" stroke-width="1"/><path d="M285 181v3" transform="rotate(150 285 196)" stroke="#5E5A80" stroke-width="1"/><path d="M285 181v3" transform="rotate(180 285 196)" stroke="#5E5A80" stroke-width="1.8"/><path d="M285 181v3" transform="rotate(210 285 196)" stroke="#5E5A80" stroke-width="1"/><path d="M285 181v3" transform="rotate(240 285 196)" stroke="#5E5A80" stroke-width="1"/><path d="M285 181v3" transform="rotate(270 285 196)" stroke="#5E5A80" stroke-width="1.8"/><path d="M285 181v3" transform="rotate(300 285 196)" stroke="#5E5A80" stroke-width="1"/><path d="M285 181v3" transform="rotate(330 285 196)" stroke="#5E5A80" stroke-width="1"/><path d="M285 196V186" stroke="#1F1B4D" stroke-width="2.2" stroke-linecap="round" transform="rotate(120 285 196)"/><path d="M285 196V183" stroke="#1F1B4D" stroke-width="1.6" stroke-linecap="round" transform="rotate(72 285 196)"/><g class="tick"><path d="M285 198V182" stroke="#F06FA8" stroke-width="1"/></g><circle cx="285" cy="196" r="1.8" fill="#1F1B4D"/>

      <!-- plant on the sill: leaves = walk-aways, bud = reward on its way -->
      <path d="M173 274C173 262 172 254 173 240" stroke="#3FA56E" stroke-width="3" fill="none" stroke-linecap="round"/>
      <path d="M173 266c-13-2-17-11-15-15 9 0 14 7 15 15z" fill="#4FB37E" stroke="#3A9566" stroke-width="1"/>
      <path d="M173 256c13-2 17-11 15-15-9 0-14 7-15 15z" fill="#5DC18C" stroke="#3A9566" stroke-width="1"/>
      <circle cx="173" cy="238" r="6.5" fill="#FF8FB1" stroke="#E5688F" stroke-width="1"/>
      <path class="tw" d="M188 228l1.6 3.6 3.6 1.6-3.6 1.6-1.6 3.6-1.6-3.6-3.6-1.6 3.6-1.6z" fill="#FFFFFF"/>
      <path d="M162 272h22l-3 20h-16z" fill="#E8876B" stroke="#C9674D" stroke-width="1"/><rect x="160" y="270" width="26" height="5" rx="2" fill="#D9705A"/>

      <!-- shelf: firefly jar (XP today, glimmering) and hourglass (time saved) -->
      <path d="M262 256h44v7h-44z" fill="url(#woodH)" stroke="#A86A43" stroke-width="1"/>
      <path d="M266 263l4 8M300 263l-4 8" stroke="#A86A43" stroke-width="2.5"/>
      <path d="M262 266h44" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="5"/>
      <circle class="pulse" cx="276" cy="238" r="22" fill="url(#jarGlow)"/>
      <rect x="265" y="222" width="22" height="34" rx="7" fill="#FFF8D6" fill-opacity="0.55" stroke="#C9B8F2" stroke-width="2"/>
      <rect x="267" y="217" width="18" height="7" rx="2" fill="#C9865B" stroke="#8A5634"/>
      <g class="tw" fill="#FFD23F"><circle cx="271" cy="248" r="2.4"/><circle cx="281" cy="240" r="2.2"/></g>
      <g class="tw2" fill="#FFE98A"><circle cx="277" cy="250" r="2.2"/><circle cx="272" cy="235" r="2"/></g>
      <g class="tw3" fill="#FFC43D"><circle cx="282" cy="249" r="2"/><circle cx="276" cy="231" r="1.8"/></g>
      <path class="tw2" d="M292 214l1.4 3.2 3.2 1.4-3.2 1.4-1.4 3.2-1.4-3.2-3.2-1.4 3.2-1.4z" fill="#FFD23F"/>
      <path d="M290 226h16M290 256h16" stroke="#8A5634" stroke-width="3" stroke-linecap="round"/>
      <path d="M292 228c0 9 12 9 12 13s-12 5-12 13h12c0-8-12-8-12-13s12-4 12-13z" fill="#FFFFFF" fill-opacity="0.75" stroke="#B9ABF7" stroke-width="1.5"/>
      <path d="M294 254c1.5-4 6.5-4 8 0z" fill="#F5BF3C"/><path d="M295.5 233h5l-2.5 3.5z" fill="#F5BF3C"/>

      <!-- mailbox -->
      <rect x="176" y="322" width="40" height="28" rx="9" fill="#F06FA8" stroke="#C84C83" stroke-width="1.5"/>
      <rect x="182" y="331" width="28" height="4" rx="2" fill="#A0294F"/>
      <path d="M186 322l6-8 6 8" fill="#FFFFFF" stroke="#DED4FF"/>
      <rect x="214" y="312" width="4" height="18" fill="#A0294F"/><rect x="214" y="312" width="11" height="7" fill="#A0294F"/>
      <path d="M178 352h36" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="4"/>

      <!-- growth marks on the corner -->
      @@MARKS@@

      <!-- night light: Blob Watcher is on -->
      <circle class="pulse" cx="156" cy="470" r="20" fill="url(#glow)"/>
      <rect x="148" y="460" width="16" height="20" rx="6" fill="#FFFFFF" stroke="#C9B8F2" stroke-width="1.5"/>
      <circle cx="156" cy="470" r="4.5" fill="#FFD66B"/>

      <!-- fridge with task notes -->
      @@FRIDGE@@
      <sc-for list="{{notes}}" as="n" hint-placeholder-count="4">
        <sc-if value="{{n.todo}}" hint-placeholder-val="{{ true }}"><polygon points="{{n.pts}}" fill="{{n.fill}}" stroke="#3B2A6B" stroke-opacity="0.25"/><circle cx="{{n.px}}" cy="{{n.py}}" r="2.2" fill="#F06FA8"/></sc-if>
        <sc-if value="{{n.done}}" hint-placeholder-val="{{ false }}">
          <g transform="{{n.tf}}"><path d="M10 1l2.6 5.4 5.9.7-4.4 4 1.2 5.9L10 14.1 4.7 17l1.2-5.9-4.4-4 5.9-.7z" transform="scale(0.75)" fill="url(#gold)" stroke="#C98A12" stroke-width="1"/></g>
        </sc-if>
      </sc-for>

      <!-- rug -->
      <ellipse cx="215" cy="700" rx="124" ry="34" fill="#3B2A6B" opacity="0.1"/>
      <ellipse cx="215" cy="696" rx="122" ry="32" fill="url(#rug)" stroke="#C3B6F3" stroke-width="2"/>
      <ellipse cx="215" cy="696" rx="102" ry="24" fill="none" stroke="#FFFFFF" stroke-width="3" stroke-dasharray="7 6"/>
      <sc-if value="{{hasStarRug}}" hint-placeholder-val="{{ false }}"><g fill="#FFD66B"><path d="M150 690l2 4 4 1-4 1-2 4-2-4-4-1 4-1z"/><path d="M280 700l2 4 4 1-4 1-2 4-2-4-4-1 4-1z"/><path d="M214 714l2 4 4 1-4 1-2 4-2-4-4-1 4-1z"/><path d="M246 680l2 4 4 1-4 1-2 4-2-4-4-1 4-1z"/></g></sc-if>

      <!-- sunlight from the window, projected onto the floor -->
      <sc-if value="{{wSun}}" hint-placeholder-val="{{ true }}"><g fill="#FFF3C4" opacity="0.38"><polygon points="132.7,612.0 195.7,612.0 195.9,654.5 123.3,654.5"/><polygon points="203.2,612.0 266.3,612.0 277.0,654.5 204.4,654.5"/><polygon points="122.2,659.3 195.9,659.3 196.0,718.7 109.1,718.7"/><polygon points="204.5,659.3 278.2,659.3 293.2,718.7 206.3,718.7"/></g></sc-if>

      <!-- desk: lamp, piggy bank, candle (drawn in the room's perspective) -->
      <polygon points="183.0,520.0 293.0,520.0 314.3,552.3 178.6,552.3" fill="#3B2A6B" opacity="0.13"/><rect x="182.4" y="463.3" width="7" height="58.6" fill="#93603C"/><rect x="286.4" y="463.3" width="7" height="58.6" fill="#93603C"/><polygon points="254.3,480.5 304.4,480.5 304.4,510.1 254.3,510.1" fill="url(#woodV2)" stroke="#A86A43" stroke-width="1.2"/><rect x="271.4" y="493.3" width="16" height="4" rx="2" fill="#8A5634"/><path d="M257.3 483.5H301.4" stroke="#FFFFFF" stroke-opacity="0.35"/><rect x="179.1" y="480.5" width="9" height="66.1" rx="1.5" fill="#A86A43"/><rect x="179.1" y="480.5" width="3" height="66.1" fill="#FFFFFF" opacity="0.15"/><rect x="298.8" y="480.5" width="9" height="66.1" rx="1.5" fill="#A86A43"/><rect x="298.8" y="480.5" width="3" height="66.1" fill="#FFFFFF" opacity="0.15"/><polygon points="183.0,450.0 293.0,450.0 306.7,466.8 181.3,466.8" fill="url(#woodTop)" stroke="#A86A43" stroke-width="1.2" stroke-linejoin="round"/><path d="M203.1 451.2L204.0 465.6" stroke="#B9774D" stroke-opacity="0.35" stroke-width="0.8"/><path d="M225.3 451.2L228.9 465.6" stroke="#B9774D" stroke-opacity="0.35" stroke-width="0.8"/><path d="M250.6 451.2L257.1 465.6" stroke="#B9774D" stroke-opacity="0.35" stroke-width="0.8"/><path d="M273.8 451.2L283.1 465.6" stroke="#B9774D" stroke-opacity="0.35" stroke-width="0.8"/><polygon points="181.3,466.8 306.7,466.8 306.7,480.5 181.3,480.5" fill="#B9774D" stroke="#8A5634" stroke-width="1"/><path d="M181.3 467.8H306.7" stroke="#E7B48A" stroke-width="1.2"/>
      <g transform="translate(-4.4 2.2)"><sc-if value="{{lampOn}}" hint-placeholder-val="{{ false }}"><ellipse cx="226" cy="446" rx="50" ry="32" fill="url(#glow)"/></sc-if>
      <path d="M210 454l-8-34 20-11" stroke="#4E4A70" stroke-width="3.5" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
      <ellipse cx="210" cy="455" rx="13" ry="3.5" fill="#4E4A70"/>
      <path d="M214 400l17-5 13 17-28 7z" fill="#FF9466" stroke="#D9703F" stroke-width="1.5" stroke-linejoin="round"/></g>
      <g transform="translate(-0.9 3.4)">
      <ellipse cx="258" cy="455" rx="18" ry="3" fill="#3B2A6B" opacity="0.18"/>
      <ellipse cx="258" cy="440" rx="17" ry="13" fill="url(#piggy)" stroke="#D97399" stroke-width="1.5"/>
      <ellipse cx="274" cy="441" rx="5" ry="4.5" fill="#FF9AB8" stroke="#D97399"/><circle cx="273" cy="440" r="0.9" fill="#A0294F"/><circle cx="275.5" cy="440" r="0.9" fill="#A0294F"/>
      <path d="M262 428l4-7 3 8z" fill="#F59AB8" stroke="#D97399"/><circle cx="266" cy="436" r="1.6" fill="#1F1B4D"/>
      <path d="M252 428h10" stroke="#A0294F" stroke-width="2" stroke-linecap="round"/>
      <path d="M248 451v4M266 451v4" stroke="#D97399" stroke-width="3" stroke-linecap="round"/>
      <circle class="tw" cx="257" cy="420" r="5" fill="url(#gold)" stroke="#C98A12"/></g>
      <g transform="translate(-22 6)">
      <rect x="301" y="430" width="11" height="20" rx="2" fill="#FFFFFF" stroke="#D9CCF7" stroke-width="1.5"/>
      <ellipse cx="306" cy="451" rx="10" ry="2.5" fill="#B9ABF7"/>
      <circle class="pulse" cx="306" cy="421" r="9" fill="url(#glow)"/>
      <ellipse cx="306" cy="422" rx="3.5" ry="6" fill="#FFB347"/><ellipse cx="306" cy="423.5" rx="1.6" ry="3" fill="#FFE38A"/></g>

      <!-- spare chair: co-focus -->
      <polygon points="190.4,548.5 236.4,548.5 242.4,573.2 188.6,573.2" fill="#3B2A6B" opacity="0.14"/><rect x="193.7" y="518.6" width="5" height="29.9" rx="2" fill="#4A3BB8"/><rect x="228.2" y="518.6" width="5" height="29.9" rx="2" fill="#4A3BB8"/><polygon points="192.7,511.7 234.1,511.7 237.8,529.1 192.5,529.1" fill="#8E7CF0" stroke="#6A57DE" stroke-width="1.5" stroke-linejoin="round"/><polygon points="192.5,529.1 237.8,529.1 237.8,536.6 192.5,536.6" fill="#6A57DE" /><rect x="193.3" y="468.6" width="6" height="100.8" rx="2.5" fill="#5B4BD6"/><rect x="194.3" y="470.6" width="1.6" height="96.8" rx="0.8" fill="#8E7CF0"/><rect x="231.1" y="468.6" width="6" height="100.8" rx="2.5" fill="#5B4BD6"/><rect x="232.1" y="470.6" width="1.6" height="96.8" rx="0.8" fill="#8E7CF0"/><rect x="193.7" y="468.6" width="42.9" height="15.1" rx="5" fill="#7A68E8" stroke="#5B4BD6" stroke-width="1.5"/><path d="M198.7 472.1H231.6" stroke="#A797F5" stroke-width="1.6" stroke-linecap="round"/><rect x="205.1" y="483.7" width="5" height="42.9" rx="2" fill="#6A57DE"/><rect x="220.2" y="483.7" width="5" height="42.9" rx="2" fill="#6A57DE"/>
      <!-- phone basket: opens today -->
      <ellipse cx="321" cy="734" rx="36" ry="6" fill="#3B2A6B" opacity="0.15"/>
      <path d="M286 700h70l-7 32h-56z" fill="#D9A066" stroke="#B9804A" stroke-width="1.5" stroke-linejoin="round"/>
      <path d="M290 710h62M292 720h58M300 700v32M314 700v32M328 700v32M342 700v32" stroke="#B9804A" stroke-width="1.2" opacity="0.8"/>
      <rect x="306" y="678" width="20" height="30" rx="4" fill="#1F1B4D"/><rect x="309" y="682" width="14" height="20" rx="2" fill="#5B4BD6"/>
      <circle cx="328" cy="680" r="6.5" fill="#F06FA8" stroke="#FFFFFF" stroke-width="1.5"/><circle cx="338" cy="669" r="4.5" fill="#F06FA8" stroke="#FFFFFF" stroke-width="1.2"/>

      <sc-if value="{{wRain}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#4E5E80" opacity="0.14"/></sc-if><sc-if value="{{wStorm}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#262C4E" opacity="0.24"/></sc-if><sc-if value="{{night}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#1A1545" opacity="0.26"/><circle cx="156" cy="470" r="32" fill="url(#glow)"/><ellipse cx="222" cy="448" rx="54" ry="34" fill="url(#glow)"/></sc-if>
    </svg>

    <div onPointerDown="{{look.down}}" onPointerMove="{{look.move}}" onPointerUp="{{look.up}}" onPointerCancel="{{look.up}}" style="position:absolute;inset:0;touch-action:none"></div>
    <button type="button" class="hot" onClick="{{goUp}}" aria-label="Stairs: go upstairs" style="left:0;top:240px;width:132px;height:476px"></button>
    <button type="button" class="hot" onClick="{{open.window}}" aria-label="Window: weather and time" style="left:144px;top:146px;width:108px;height:80px"></button>
    <button type="button" class="hot" onClick="{{open.plant}}" aria-label="Plant: walk-aways" style="left:154px;top:226px;width:44px;height:68px"></button>
    <button type="button" class="hot" onClick="{{open.jar}}" aria-label="Firefly jar: XP today" style="left:258px;top:206px;width:32px;height:54px"></button>
    <button type="button" class="hot" onClick="{{open.hourglass}}" aria-label="Hourglass: time saved" style="left:290px;top:212px;width:20px;height:48px"></button>
    <button type="button" class="hot" onClick="{{open.mailbox}}" aria-label="Mailbox: friends" style="left:172px;top:306px;width:56px;height:48px"></button>
    <button type="button" class="hot" onClick="{{open.marks}}" aria-label="Growth marks: level" style="left:310px;top:290px;width:20px;height:176px"></button>
    <button type="button" class="hot" onClick="{{open.nightlight}}" aria-label="Night light: Blob Watcher" style="left:134px;top:448px;width:44px;height:44px"></button>
    <button type="button" class="hot" onClick="{{open.desk}}" aria-label="Desk and lamp: focus" style="left:180px;top:394px;width:56px;height:90px"></button>
    <button type="button" class="hot" onClick="{{open.piggy}}" aria-label="Piggy bank: coins and shop" style="left:236px;top:412px;width:44px;height:52px"></button>
    <button type="button" class="hot" onClick="{{open.candle}}" aria-label="Candle: focus minutes" style="left:280px;top:412px;width:44px;height:50px"></button>
    <button type="button" class="hot" onClick="{{open.chair}}" aria-label="Spare chair: co-focus" style="left:188px;top:486px;width:54px;height:94px"></button>
    <button type="button" class="hot" onClick="{{open.fridge}}" aria-label="Fridge: tasks" style="left:332px;top:280px;width:56px;height:360px"></button>
    <button type="button" class="hot" onClick="{{open.basket}}" aria-label="Phone basket: app opens" style="left:284px;top:662px;width:74px;height:74px"></button>
    <sc-if value="{{onFloor}}" hint-placeholder-val="{{ true }}"><button type="button" class="hot" onClick="{{blobTap}}" onPointerDown="{{rub.down}}" onPointerMove="{{rub.move}}" onPointerUp="{{rub.up}}" onPointerCancel="{{rub.up}}" aria-label="Mochi: tap for mood, or rub gently" style="left:166px;top:584px;width:100px;height:100px;touch-action:none"></button></sc-if>
  </div>
  </sc-if>

  <!-- ===================== FIRST FLOOR ===================== -->
  <sc-if value="{{upstairs}}" hint-placeholder-val="{{ @@UP_DEFAULT@@ }}">
  <div class="{{upAnim}}" style="position:absolute;left:0;top:0;width:390px;height:844px">
    <svg width="390" height="844" viewBox="0 0 390 844" role="img" class="{{shake}}" aria-label="Inside Mochi's house, first floor: stairs down at the front left, an app locker, a calendar, a window, the bed, a wardrobe on the right wall, an egg and a toolbox" style="position:absolute;left:0;top:0">
      @@WALLS_B@@
      @@CROWN@@
      <rect x="80" y="232" width="230" height="5" fill="#FFFFFF" opacity="0.8"/>
      @@BASEBOARD@@
      @@SHADE@@
      @@FLOOR@@

      <!-- app locker: the guarded apps are only seen once it's unlocked -->
      <rect x="86" y="504" width="64" height="12" rx="4" fill="#3B2A6B" opacity="0.16"/><rect x="90" y="246" width="56" height="262" rx="4" fill="#2E2752"/><path d="M94 320H142M94 400H142" stroke="#4D4380" stroke-width="3"/><sc-if value="{{lockerOpen}}" hint-placeholder-val="{{ false }}"><rect x="102" y="296" width="20" height="20" rx="5" fill="#F06FA8"/><circle cx="112" cy="306" r="4.6" fill="none" stroke="#FFFFFF" stroke-width="2"/><rect x="124" y="296" width="20" height="20" rx="5" fill="#E53935"/><path d="M131 301l7 5-7 5z" fill="#FFFFFF"/><rect x="112" y="376" width="20" height="20" rx="5" fill="#1F1B4D"/><path d="M123 379v9a3 3 0 1 1-3-3" stroke="#FFFFFF" stroke-width="2" fill="none"/></sc-if><g class="{{doorClass}}"><rect x="90" y="246" width="56" height="262" rx="4" fill="url(#metal)" stroke="#5D6FA6" stroke-width="2"/><rect x="95" y="252" width="46" height="250" rx="3" fill="none" stroke="#7E92C9" stroke-width="1.5"/><path d="M102 262H134" stroke="#5D6FA6" stroke-width="2.5" stroke-linecap="round"/><path d="M102 263.5H134" stroke="#D4DEF7" stroke-width="1" stroke-linecap="round"/><path d="M102 270H134" stroke="#5D6FA6" stroke-width="2.5" stroke-linecap="round"/><path d="M102 271.5H134" stroke="#D4DEF7" stroke-width="1" stroke-linecap="round"/><path d="M102 278H134" stroke="#5D6FA6" stroke-width="2.5" stroke-linecap="round"/><path d="M102 279.5H134" stroke="#D4DEF7" stroke-width="1" stroke-linecap="round"/><path d="M102 286H134" stroke="#5D6FA6" stroke-width="2.5" stroke-linecap="round"/><path d="M102 287.5H134" stroke="#D4DEF7" stroke-width="1" stroke-linecap="round"/><path d="M102 470H134" stroke="#5D6FA6" stroke-width="2.5" stroke-linecap="round"/><path d="M102 478H134" stroke="#5D6FA6" stroke-width="2.5" stroke-linecap="round"/><path d="M102 486H134" stroke="#5D6FA6" stroke-width="2.5" stroke-linecap="round"/><rect x="104" y="304" width="28" height="14" rx="2" fill="#FFFFFF" stroke="#5D6FA6"/><path d="M108 311h20" stroke="#B9C3E2" stroke-width="2"/><rect x="134" y="372" width="5" height="40" rx="2.5" fill="#5D6FA6"/><rect x="135" y="374" width="1.6" height="36" fill="#D4DEF7"/><rect x="91" y="248" width="4" height="16" rx="1" fill="#6F81B8"/><rect x="91" y="490" width="4" height="16" rx="1" fill="#6F81B8"/><rect x="91" y="369" width="4" height="16" rx="1" fill="#6F81B8"/><g class="{{shackleClass}}"><path d="M131 424v-7a6 6 0 0 1 12 0v7" stroke="#C98A12" stroke-width="3" fill="none"/></g><rect x="127" y="422" width="20" height="17" rx="3" fill="url(#gold)" stroke="#C98A12"/><circle cx="137" cy="429" r="2" fill="#8A5A0A"/><path d="M137 430v4" stroke="#8A5A0A" stroke-width="1.6"/></g><path class="tw" d="M150 412l1.4 3.2 3.2 1.4-3.2 1.4-1.4 3.2-1.4-3.2-3.2-1.4 3.2-1.4z" fill="#FFFFFF"/>

      <!-- calendar: streak hearts -->
      <path d="M152 214h52" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="5"/>
      <rect x="150" y="156" width="54" height="56" rx="6" fill="#FFFFFF" stroke="#E2D6FA" stroke-width="1.5"/>
      <rect x="150" y="156" width="54" height="14" rx="6" fill="#F06FA8"/><rect x="150" y="163" width="54" height="7" fill="#F06FA8"/>
      <circle cx="163" cy="154" r="2.6" fill="#4535B8"/><circle cx="191" cy="154" r="2.6" fill="#4535B8"/>
      <g fill="#F06FA8"><path d="M160 181c-2-3-5-1-3.5 2l3.5 3.5 3.5-3.5c1.5-3-1.5-5-3.5-2z"/><path d="M172 181c-2-3-5-1-3.5 2l3.5 3.5 3.5-3.5c1.5-3-1.5-5-3.5-2z"/><path d="M184 181c-2-3-5-1-3.5 2l3.5 3.5 3.5-3.5c1.5-3-1.5-5-3.5-2z"/><path d="M196 181c-2-3-5-1-3.5 2l3.5 3.5 3.5-3.5c1.5-3-1.5-5-3.5-2z"/><path d="M160 195c-2-3-5-1-3.5 2l3.5 3.5 3.5-3.5c1.5-3-1.5-5-3.5-2z"/></g>
      <g fill="#EEE8FF"><rect x="169" y="193" width="6" height="6" rx="1.5"/><rect x="181" y="193" width="6" height="6" rx="1.5"/><rect x="193" y="193" width="6" height="6" rx="1.5"/></g>

      <!-- window: the live view outside -->
      <rect x="220" y="150" width="76" height="90" rx="5" fill="#FFFFFF" stroke="#E2D6FA" stroke-width="2"/><rect x="226" y="156" width="64" height="78" fill="#E6DEFA"/><clipPath id="winF"><rect x="226" y="164.7" width="59.2" height="69.3"/></clipPath><g clip-path="url(#winF)"><sc-if value="{{wSun}}" hint-placeholder-val="{{ true }}"><rect x="226" y="164.7" width="59.2" height="69.3" fill="url(#skyDay)"/><circle class="pulse" cx="269.8" cy="178.6" r="11.8" fill="#FFE9A8" opacity="0.5"/><circle cx="269.8" cy="178.6" r="5.9" fill="#FFD66B"/></sc-if><sc-if value="{{wRain}}" hint-placeholder-val="{{ false }}"><rect x="226" y="164.7" width="59.2" height="69.3" fill="url(#skyRain)"/></sc-if><sc-if value="{{wStorm}}" hint-placeholder-val="{{ false }}"><rect x="226" y="164.7" width="59.2" height="69.3" fill="url(#skyStorm)"/><rect class="flash" x="226" y="164.7" width="59.2" height="69.3" fill="#E9E6FF"/><path class="flash" d="M247.3 164.7 l-6 18.0 h7 l-9 20.8 l16 -24.9 h-7 l6 -13.9z" fill="#FFF6C8"/></sc-if><sc-if value="{{wNight}}" hint-placeholder-val="{{ false }}"><rect x="226" y="164.7" width="59.2" height="69.3" fill="url(#skyNight)"/><circle cx="268.6" cy="178.6" r="5.9" fill="#FFF4CC"/><circle cx="271.6" cy="176.8" r="5.3" fill="#26245E"/><g class="tw" fill="#FFFFFF"><circle cx="234.3" cy="173.0" r="1.4"/><circle cx="249.7" cy="185.5" r="1.1"/></g><g class="tw2" fill="#FFFFFF"><circle cx="243.8" cy="171.6" r="1"/><circle cx="258.6" cy="193.8" r="1.3"/></g></sc-if><sc-if value="{{wSun}}" hint-placeholder-val="{{ true }}"><g class="drift1"><g opacity="0.95" fill="#FFFFFF"><ellipse cx="216" cy="185.5" rx="10.4" ry="4.4"/><circle cx="211.6" cy="182.5" r="4.4"/><circle cx="219.0" cy="181.0" r="5.5"/></g></g><g class="drift2"><g opacity="0.85" fill="#FFFFFF"><ellipse cx="186" cy="175.1" rx="7.5" ry="3.2"/><circle cx="182.8" cy="172.9" r="3.2"/><circle cx="188.2" cy="171.9" r="4.0"/></g></g><g class="fly"><path d="M206 192.4q3-3 6 0q3-3 6 0" stroke="#4E4A70" stroke-width="1.4" fill="none" stroke-linecap="round"/></g></sc-if><sc-if value="{{wet}}" hint-placeholder-val="{{ false }}"><g class="drift3"><g opacity="0.95" fill="#8E96B0"><ellipse cx="206" cy="175.8" rx="11.8" ry="5.1"/><circle cx="200.9" cy="172.4" r="5.1"/><circle cx="209.4" cy="170.7" r="6.3"/></g></g><g class="drift4"><g opacity="0.9" fill="#A6ADC4"><ellipse cx="176" cy="185.5" rx="9.8" ry="4.2"/><circle cx="171.8" cy="182.7" r="4.2"/><circle cx="178.8" cy="181.3" r="5.2"/></g></g><g class="drift1"><g opacity="0.9" fill="#7D85A0"><ellipse cx="243.8" cy="170.2" rx="11.1" ry="4.7"/><circle cx="239.0" cy="167.1" r="4.7"/><circle cx="246.9" cy="165.5" r="5.9"/></g></g></sc-if><sc-if value="{{wNight}}" hint-placeholder-val="{{ false }}"><g class="drift2"><g opacity="0.8" fill="#4A4690"><ellipse cx="196" cy="189.0" rx="9.2" ry="3.9"/><circle cx="192.1" cy="186.3" r="3.9"/><circle cx="198.6" cy="185.0" r="4.9"/></g></g></sc-if><path d="M226 214.6C240.8 209.1 255.6 211.1 262.7 213.9S279.3 209.7 285.2 212.5V234.0H226Z" fill="{{hillFar}}"/><path d="M226 221.5C243.8 216.0 261.5 218.8 285.2 217.4V234.0H226Z" fill="{{hillNear}}"/><g class="{{swayClass}}"><path d="M238.7 216.7h3l-0.6 -10.0h-1.8z" fill="#7A5134"/><ellipse cx="240.2" cy="202.9" rx="5.9" ry="7.5" fill="{{treeCol}}"/><ellipse cx="237.8" cy="201.2" rx="3.0" ry="4.0" fill="#FFFFFF" opacity="0.12"/></g><sc-if value="{{wet}}" hint-placeholder-val="{{ false }}"><g class="rainfall"><path d="M212.0 124.7l-2.4 8 M215.5 144.7l-2.4 8 M212.0 164.7l-2.4 8 M215.5 184.7l-2.4 8 M212.0 204.7l-2.4 8 M215.5 224.7l-2.4 8 M219.0 124.7l-2.4 8 M222.5 144.7l-2.4 8 M219.0 164.7l-2.4 8 M222.5 184.7l-2.4 8 M219.0 204.7l-2.4 8 M222.5 224.7l-2.4 8 M226.0 124.7l-2.4 8 M229.5 144.7l-2.4 8 M226.0 164.7l-2.4 8 M229.5 184.7l-2.4 8 M226.0 204.7l-2.4 8 M229.5 224.7l-2.4 8 M233.0 124.7l-2.4 8 M236.5 144.7l-2.4 8 M233.0 164.7l-2.4 8 M236.5 184.7l-2.4 8 M233.0 204.7l-2.4 8 M236.5 224.7l-2.4 8 M240.0 124.7l-2.4 8 M243.5 144.7l-2.4 8 M240.0 164.7l-2.4 8 M243.5 184.7l-2.4 8 M240.0 204.7l-2.4 8 M243.5 224.7l-2.4 8 M247.0 124.7l-2.4 8 M250.5 144.7l-2.4 8 M247.0 164.7l-2.4 8 M250.5 184.7l-2.4 8 M247.0 204.7l-2.4 8 M250.5 224.7l-2.4 8 M254.0 124.7l-2.4 8 M257.5 144.7l-2.4 8 M254.0 164.7l-2.4 8 M257.5 184.7l-2.4 8 M254.0 204.7l-2.4 8 M257.5 224.7l-2.4 8 M261.0 124.7l-2.4 8 M264.5 144.7l-2.4 8 M261.0 164.7l-2.4 8 M264.5 184.7l-2.4 8 M261.0 204.7l-2.4 8 M264.5 224.7l-2.4 8 M268.0 124.7l-2.4 8 M271.5 144.7l-2.4 8 M268.0 164.7l-2.4 8 M271.5 184.7l-2.4 8 M268.0 204.7l-2.4 8 M271.5 224.7l-2.4 8 M275.0 124.7l-2.4 8 M278.5 144.7l-2.4 8 M275.0 164.7l-2.4 8 M278.5 184.7l-2.4 8 M275.0 204.7l-2.4 8 M278.5 224.7l-2.4 8 M282.0 124.7l-2.4 8 M285.5 144.7l-2.4 8 M282.0 164.7l-2.4 8 M285.5 184.7l-2.4 8 M282.0 204.7l-2.4 8 M285.5 224.7l-2.4 8 M289.0 124.7l-2.4 8 M292.5 144.7l-2.4 8 M289.0 164.7l-2.4 8 M292.5 184.7l-2.4 8 M289.0 204.7l-2.4 8 M292.5 224.7l-2.4 8 M296.0 124.7l-2.4 8 M299.5 144.7l-2.4 8 M296.0 164.7l-2.4 8 M299.5 184.7l-2.4 8 M296.0 204.7l-2.4 8 M299.5 224.7l-2.4 8" stroke="#DDE6FF" stroke-opacity="0.75" stroke-width="1.1" stroke-linecap="round"/></g><g fill="#EAF0FF" opacity="0.8"><ellipse class="slide1" cx="237.8" cy="178.6" rx="1.6" ry="2.2"/><ellipse class="slide2" cx="265.1" cy="173.0" rx="1.4" ry="2"/><ellipse class="slide3" cx="252.6" cy="199.3" rx="1.5" ry="2.1"/><circle cx="274.5" cy="206.3" r="1.2"/><circle cx="233.1" cy="213.2" r="1"/></g></sc-if></g><path d="M230.7 202.8L250.9 166.7h5.9L233.1 214.6z" fill="#FFFFFF" opacity="0.14"/><polygon points="290,156 285.2,164.7 285.2,234 290,234" fill="#E2D9F7"/><polygon points="226,156 290,156 285.2,164.7 226,164.7" fill="#D8CDF3"/><path d="M255.6 164.7V234M226 198.0H285.2" stroke="#FFFFFF" stroke-width="3.5"/><rect x="214" y="238" width="88" height="7" rx="2" fill="#FFFFFF" stroke="#E2D6FA"/><path d="M216 246h84" stroke="#3B2A6B" stroke-opacity="0.1" stroke-width="3"/><path d="M206 144H310" stroke="#A86A43" stroke-width="3.5" stroke-linecap="round"/><circle cx="205" cy="144" r="3.5" fill="#8A5634"/><circle cx="311" cy="144" r="3.5" fill="#8A5634"/><path d="M208 146H224C222 206 228 256 220 268C218 286 222 230 226 250H210C212 266 206 206 208 146Z" fill="url(#curtainB)"/><path d="M212.8 148C214.3 206 211.3 266 213.8 248" stroke="#5FA889" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><path d="M217.9 148C219.4 206 216.4 266 218.9 248" stroke="#5FA889" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><circle cx="210.4" cy="145" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="216.0" cy="145" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="221.6" cy="145" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><path d="M308 146H292C294 206 288 256 296 268C298 286 294 230 290 250H306C304 266 310 206 308 146Z" fill="url(#curtainB)"/><path d="M296.8 148C298.3 206 295.3 266 297.8 248" stroke="#5FA889" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><path d="M301.9 148C303.4 206 300.4 266 302.9 248" stroke="#5FA889" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><circle cx="294.4" cy="145" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="300.0" cy="145" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="305.6" cy="145" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/>

      <!-- name plate -->
      <rect x="186" y="294" width="84" height="28" rx="10" fill="#FFFFFF" stroke="#E2D6FA" stroke-width="2"/>
      <path d="M190 324h76" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="4"/>
      <text x="228" y="313" text-anchor="middle" font-family="Fredoka, sans-serif" font-weight="600" font-size="15" fill="#1F1B4D">Mochi</text>

      <!-- nightstand -->
      <polygon points="283.0,520.0 307.0,520.0 323.8,548.5 295.1,548.5" fill="#3B2A6B" opacity="0.14"/><polygon points="294.4,488.2 321.6,488.2 321.6,544.7 294.4,544.7" fill="url(#woodV2)" stroke="#A86A43" stroke-width="1.2"/><path d="M296.4 515.3H319.6" stroke="#A86A43" stroke-width="1.2"/><circle cx="308.0" cy="504.3" r="1.8" fill="#8A5634"/><circle cx="308.0" cy="526.3" r="1.8" fill="#8A5634"/><polygon points="283.0,470.0 307.0,470.0 321.6,488.2 294.4,488.2" fill="url(#woodTop)" stroke="#A86A43" stroke-width="1.2"/><circle class="pulse" cx="301.5" cy="457.1" r="16" fill="url(#glow)"/><rect x="300.0" y="461.1" width="3" height="16" fill="#8A5634"/><ellipse cx="301.5" cy="478.1" rx="6" ry="2" fill="#8A5634"/><path d="M293.5 463.1L296.5 451.1H306.5L309.5 463.1Z" fill="#FFE7B0" stroke="#E8B860" stroke-width="1"/>
      <!-- bed: weekly dream -->
      <polygon points="151.0,520.0 279.0,520.0 337.8,645.4 118.6,645.4" fill="#3B2A6B" opacity="0.16"/><path d="M149 472V384Q215.0 332 281 384V472Z" fill="url(#woodV)" stroke="#8A5634" stroke-width="2"/><path d="M157 466V390Q215.0 346 273 390V466Z" fill="url(#tuft)" stroke="#C9865B" stroke-width="1.5"/><circle cx="181.0" cy="392" r="2.4" fill="#C9A6E8"/><circle cx="180.4" cy="391.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><circle cx="215.0" cy="380" r="2.4" fill="#C9A6E8"/><circle cx="214.4" cy="379.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><circle cx="249.0" cy="392" r="2.4" fill="#C9A6E8"/><circle cx="248.4" cy="391.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><circle cx="198.0" cy="414" r="2.4" fill="#C9A6E8"/><circle cx="197.4" cy="413.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><circle cx="232.0" cy="414" r="2.4" fill="#C9A6E8"/><circle cx="231.4" cy="413.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><circle cx="181.0" cy="436" r="2.4" fill="#C9A6E8"/><circle cx="180.4" cy="435.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><circle cx="215.0" cy="436" r="2.4" fill="#C9A6E8"/><circle cx="214.4" cy="435.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><circle cx="249.0" cy="436" r="2.4" fill="#C9A6E8"/><circle cx="248.4" cy="435.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><rect x="128.4" y="598.9" width="10" height="38.9" rx="2" fill="#8A5634"/><rect x="316.4" y="598.9" width="10" height="38.9" rx="2" fill="#8A5634"/><polygon points="126.5,571.2 328.7,571.2 328.7,600.6 126.5,600.6" fill="url(#woodV)" stroke="#8A5634" stroke-width="1.5"/><polygon points="155.0,450.0 275.0,450.0 324.6,524.4 130.2,524.4" fill="#FBF9FF" stroke="#DCD2F2" stroke-width="1.5"/><polygon points="130.2,524.4 324.6,524.4 324.6,569.8 130.2,569.8" fill="#F2EEFB" stroke="#DCD2F2" stroke-width="1.5"/><ellipse cx="186.4" cy="472.2" rx="27.8" ry="4" fill="#3B2A6B" opacity="0.12"/><path d="M160.3 415.7Q184.8 407.7 209.3 415.7Q216.9 442.4 212.4 469.2Q183.4 475.2 154.4 469.2Q151.4 442.4 160.3 415.7Z" fill="url(#pillowG)" stroke="#CFC3EE" stroke-width="1.5" stroke-linejoin="round"/><path d="M165.0 420.5Q186.4 414.5 205.2 420.5Q212.5 442.4 207.7 464.4Q186.4 469.2 160.2 464.4Q160.2 442.4 165.0 420.5Z" fill="none" stroke="#E4DCF6" stroke-width="1.2" stroke-dasharray="2 2"/><path d="M163.3 418.7Q169.3 421.7 173.3 427.7" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M206.3 418.7Q200.3 421.7 196.3 427.7" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M157.4 466.2Q163.4 463.2 167.4 457.2" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M209.4 466.2Q203.4 463.2 199.4 457.2" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M160.4 466.2Q186.4 471.2 206.4 466.2" stroke="#CFC3EE" stroke-opacity="0.7" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M164.3 418.7Q184.8 411.7 203.3 417.7" stroke="#FFFFFF" stroke-width="2.5" fill="none" stroke-linecap="round" opacity="0.9"/><ellipse cx="251.8" cy="472.2" rx="27.8" ry="4" fill="#3B2A6B" opacity="0.12"/><path d="M221.5 415.7Q246.0 407.7 270.5 415.7Q282.2 442.4 282.0 469.2Q253.0 475.2 224.0 469.2Q216.8 442.4 221.5 415.7Z" fill="url(#pillowG)" stroke="#CFC3EE" stroke-width="1.5" stroke-linejoin="round"/><path d="M226.9 420.5Q251.8 414.5 267.1 420.5Q281.4 442.4 276.6 464.4Q251.8 469.2 229.0 464.4Q222.1 442.4 226.9 420.5Z" fill="none" stroke="#E4DCF6" stroke-width="1.2" stroke-dasharray="2 2"/><path d="M224.5 418.7Q230.5 421.7 234.5 427.7" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M267.5 418.7Q261.5 421.7 257.5 427.7" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M227.0 466.2Q233.0 463.2 237.0 457.2" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M279.0 466.2Q273.0 463.2 269.0 457.2" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M230.0 466.2Q251.8 471.2 276.0 466.2" stroke="#CFC3EE" stroke-opacity="0.7" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M225.5 418.7Q246.0 411.7 264.5 417.7" stroke="#FFFFFF" stroke-width="2.5" fill="none" stroke-linecap="round" opacity="0.9"/><path d="M144.6 469.2L293.4 469.2L328.7 519.1L126.5 519.1Z" fill="url(#quiltTop)" stroke="#E07F57" stroke-width="1.5" stroke-linejoin="round"/><path d="M169.4 478.5L162.6 517.9" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="1.2" stroke-dasharray="4 3"/><path d="M220.6 478.5L227.4 517.9" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="1.2" stroke-dasharray="4 3"/><path d="M271.8 478.5L292.2 517.9" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="1.2" stroke-dasharray="4 3"/><path d="M142.8 490.1L302.4 490.1" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="1.2" stroke-dasharray="4 3"/><path d="M138.0 504.0L312.0 504.0" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="1.2" stroke-dasharray="4 3"/><path d="M143.2 497.0Q157.1 506.3 163.0 515.6" stroke="#D9714A" stroke-opacity="0.22" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M152.4 484.3Q171.8 498.8 179.2 513.3" stroke="#D9714A" stroke-opacity="0.22" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M304.4 497.0Q293.7 506.3 291.0 515.6" stroke="#D9714A" stroke-opacity="0.22" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M290.8 484.3Q276.4 498.8 274.0 513.3" stroke="#D9714A" stroke-opacity="0.22" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M132.2 514.4L321.4 514.4" stroke="#FFFFFF" stroke-opacity="0.35" stroke-width="2.5" stroke-linecap="round"/><polygon points="144.6,469.2 293.4,469.2 298.3,476.2 142.1,476.2" fill="#FFFFFF" stroke="#E4DCF6" stroke-width="1.2"/><path d="M142.1 477.7L298.3 477.7" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="2"/><path d="M126.5 519.1L328.7 519.1L329.7 592.4Q312.7 595.4 295.7 592.4Q278.6 597.4 261.6 592.4Q244.6 595.4 227.6 592.4Q210.6 597.4 193.6 592.4Q176.6 595.4 159.5 592.4Q142.5 597.4 125.5 592.4Z" fill="url(#quiltFront)" stroke="#E07F57" stroke-width="1.5" stroke-linejoin="round"/><path d="M159.5 523.1C161.5 543.1 157.5 576.4 159.5 594.4" stroke="#C9603A" stroke-opacity="0.2" stroke-width="5" fill="none" stroke-linecap="round"/><path d="M162.5 525.1C164.5 543.1 160.5 576.4 162.5 592.4" stroke="#FFFFFF" stroke-opacity="0.3" stroke-width="1.5" fill="none"/><path d="M193.6 523.1C195.6 543.1 191.6 576.4 193.6 594.4" stroke="#C9603A" stroke-opacity="0.2" stroke-width="5" fill="none" stroke-linecap="round"/><path d="M196.6 525.1C198.6 543.1 194.6 576.4 196.6 592.4" stroke="#FFFFFF" stroke-opacity="0.3" stroke-width="1.5" fill="none"/><path d="M227.6 523.1C229.6 543.1 225.6 576.4 227.6 594.4" stroke="#C9603A" stroke-opacity="0.2" stroke-width="5" fill="none" stroke-linecap="round"/><path d="M230.6 525.1C232.6 543.1 228.6 576.4 230.6 592.4" stroke="#FFFFFF" stroke-opacity="0.3" stroke-width="1.5" fill="none"/><path d="M261.6 523.1C263.6 543.1 259.6 576.4 261.6 594.4" stroke="#C9603A" stroke-opacity="0.2" stroke-width="5" fill="none" stroke-linecap="round"/><path d="M264.6 525.1C266.6 543.1 262.6 576.4 264.6 592.4" stroke="#FFFFFF" stroke-opacity="0.3" stroke-width="1.5" fill="none"/><path d="M295.7 523.1C297.7 543.1 293.7 576.4 295.7 594.4" stroke="#C9603A" stroke-opacity="0.2" stroke-width="5" fill="none" stroke-linecap="round"/><path d="M298.7 525.1C300.7 543.1 296.7 576.4 298.7 592.4" stroke="#FFFFFF" stroke-opacity="0.3" stroke-width="1.5" fill="none"/><path d="M126.5 520.1L328.7 520.1" stroke="#FFC2A4" stroke-width="2"/>
      <g transform="translate(-6 -8)"><path d="M288 350c0-8 10-10 13-4 3-7 15-5 14 3 7 0 8 10 0 10h-25c-7 0-8-9-2-9z" fill="#FFFFFF" stroke="#DED4FF" stroke-width="1.5"/><path d="M295 351h7l-7 6h7M308 349h5l-5 5h5" stroke="#8E7CF0" stroke-width="1.6" fill="none" stroke-linecap="round" stroke-linejoin="round"/></g>

      <!-- wardrobe on the right wall -->
      @@WARDROBE@@
      <path class="tw" d="M340 214l1.6 3.6 3.6 1.6-3.6 1.6-1.6 3.6-1.6-3.6-3.6-1.6 3.6-1.6z" fill="#FFD66B"/>

      <!-- rug, egg, toolbox -->
      <ellipse cx="214" cy="716" rx="112" ry="30" fill="url(#rugB)" stroke="#F2B9A4" stroke-width="2"/>
      <ellipse cx="214" cy="716" rx="92" ry="22" fill="none" stroke="#FFFFFF" stroke-width="3" stroke-dasharray="7 6"/>
      <ellipse cx="350" cy="702" rx="28" ry="6" fill="#3B2A6B" opacity="0.15"/>
      <ellipse cx="350" cy="672" rx="15" ry="19" fill="#FFF6D6" stroke="#E9B949" stroke-width="1.5"/>
      <path d="M344 662c-3 2-4 6-3 9" stroke="#FFFFFF" stroke-width="2.5" stroke-linecap="round" fill="none"/>
      <path d="M338 670l5 4 4-5 5 5 6-4" stroke="#D99A1F" stroke-width="1.6" fill="none" stroke-linejoin="round"/>
      <path d="M330 680c4 12 36 12 40 0v9c-4 7-36 7-40 0z" fill="#B9804A" stroke="#8A5634"/>
      <path d="M334 686l6 4M346 688l5 3M358 686l6 3" stroke="#8A5634" stroke-width="1.2"/>
      <ellipse cx="320" cy="736" rx="32" ry="5" fill="#3B2A6B" opacity="0.15"/>
      <rect x="292" y="708" width="58" height="26" rx="5" fill="#5AAEF0" stroke="#2F7FC2" stroke-width="1.5"/>
      <path d="M292 718h58" stroke="#2F7FC2" stroke-width="1.5"/>
      <path d="M311 708v-7h20v7" stroke="#1F5C99" stroke-width="3" fill="none"/>
      <rect x="316" y="715" width="10" height="6" rx="1.5" fill="#FFD66B" stroke="#B88A1C"/>

      <!-- stairs down (tap to go downstairs) -->
      @@STAIRS_DOWN@@

      <sc-if value="{{wRain}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#4E5E80" opacity="0.14"/></sc-if><sc-if value="{{wStorm}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#262C4E" opacity="0.24"/></sc-if><sc-if value="{{night}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#1A1545" opacity="0.3"/></sc-if>
    </svg>

    <div onPointerDown="{{look.down}}" onPointerMove="{{look.move}}" onPointerUp="{{look.up}}" onPointerCancel="{{look.up}}" style="position:absolute;inset:0;touch-action:none"></div>
    <button type="button" class="hot" onClick="{{goDown}}" aria-label="Stairs: go downstairs" style="left:0;top:518px;width:122px;height:206px"></button>
    <button type="button" class="hot" onClick="{{unlockLocker}}" aria-label="App locker: unlock to see your guarded apps" style="left:84px;top:242px;width:68px;height:272px"></button>
    <button type="button" class="hot" onClick="{{open.calendar}}" aria-label="Calendar: streak" style="left:146px;top:146px;width:62px;height:70px"></button>
    <button type="button" class="hot" onClick="{{open.window}}" aria-label="Window: weather and time" style="left:208px;top:144px;width:100px;height:104px"></button>
    <button type="button" class="hot" onClick="{{open.nameplate}}" aria-label="Name plate: rename" style="left:182px;top:288px;width:92px;height:40px"></button>
    <button type="button" class="hot" onClick="{{open.bed}}" aria-label="Bed: weekly dream" style="left:124px;top:334px;width:206px;height:262px"></button>
    <button type="button" class="hot" onClick="{{open.wardrobe}}" aria-label="Wardrobe: dress up" style="left:324px;top:146px;width:64px;height:500px"></button>
    <button type="button" class="hot" onClick="{{open.egg}}" aria-label="Egg: baby blob" style="left:326px;top:648px;width:50px;height:58px"></button>
    <button type="button" class="hot" onClick="{{open.toolbox}}" aria-label="Toolbox: settings" style="left:286px;top:698px;width:70px;height:46px"></button>
    <button type="button" class="hot" onClick="{{blobTap}}" onPointerDown="{{rub.down}}" onPointerMove="{{rub.move}}" onPointerUp="{{rub.up}}" onPointerCancel="{{rub.up}}" aria-label="Mochi: tap for mood, or rub gently" style="left:166px;top:650px;width:96px;height:96px;touch-action:none"></button>
  </div>
  </sc-if>

  <!-- Mochi: follows you between floors -->
  <svg width="390" height="844" viewBox="0 0 390 844" aria-hidden="true" style="position:absolute;left:0;top:0;pointer-events:none">
    <sc-if value="{{atDesk}}" hint-placeholder-val="{{ false }}">
      <svg x="166.3" y="434.4" width="96" height="96" viewBox="0 0 200 200">
        <ellipse cx="34" cy="120" rx="12" ry="8" transform="rotate(30 34 120)" fill="url(#body)" stroke="#3B2A6B" stroke-opacity="0.18" stroke-width="3"/><ellipse cx="166" cy="120" rx="12" ry="8" transform="rotate(-30 166 120)" fill="url(#body)" stroke="#3B2A6B" stroke-opacity="0.18" stroke-width="3"/><path d="M100 34C136 34 156 60 158 92C160 116 176 130 174 152C172 172 146 178 100 178C54 178 28 172 26 152C24 130 40 116 42 92C44 60 64 34 100 34Z" fill="url(#body)" stroke="#3B2A6B" stroke-opacity="0.18" stroke-width="3"/><ellipse cx="128" cy="62" rx="15" ry="8" fill="#FFFFFF" opacity="0.5" transform="rotate(25 128 62)"/><path d="M76 168Q100 176 124 168" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="4" fill="none" stroke-linecap="round"/>
        <sc-if value="{{hatBeret}}" hint-placeholder-val="{{ true }}"><ellipse cx="100" cy="34" rx="46" ry="13" fill="#5B4BD6" transform="rotate(10 100 34)"/><circle cx="100" cy="20" r="7" fill="#5B4BD6"/></sc-if>
        <sc-if value="{{hatFlowers}}" hint-placeholder-val="{{ false }}"><circle cx="62" cy="46" r="11" fill="#FF8FB1"/><circle cx="100" cy="32" r="11" fill="#FFD66B"/><circle cx="138" cy="46" r="11" fill="#FF8FB1"/><circle cx="81" cy="37" r="9" fill="#FFFFFF"/><circle cx="119" cy="37" r="9" fill="#FFFFFF"/></sc-if>
        <sc-if value="{{glasses}}" hint-placeholder-val="{{ false }}"><path d="M40 98H60M140 98H160" stroke="#1F1B4D" stroke-width="5" stroke-linecap="round"/></sc-if>
      </svg>
      <rect x="193.3" y="468.6" width="6" height="100.8" rx="2.5" fill="#5B4BD6"/><rect x="194.3" y="470.6" width="1.6" height="96.8" rx="0.8" fill="#8E7CF0"/><rect x="231.1" y="468.6" width="6" height="100.8" rx="2.5" fill="#5B4BD6"/><rect x="232.1" y="470.6" width="1.6" height="96.8" rx="0.8" fill="#8E7CF0"/><rect x="193.7" y="468.6" width="42.9" height="15.1" rx="5" fill="#7A68E8" stroke="#5B4BD6" stroke-width="1.5"/><path d="M198.7 472.1H231.6" stroke="#A797F5" stroke-width="1.6" stroke-linecap="round"/><rect x="205.1" y="483.7" width="5" height="42.9" rx="2" fill="#6A57DE"/><rect x="220.2" y="483.7" width="5" height="42.9" rx="2" fill="#6A57DE"/>
    </sc-if>
    <sc-if value="{{onFloor}}" hint-placeholder-val="{{ true }}">
      <ellipse cx="{{blob.cx}}" cy="{{blob.sy}}" rx="46" ry="8" fill="#1F1B4D" opacity="0.16"/>
      <g class="{{blobAnim}}"><g id="jelly">
        <svg x="{{blob.x}}" y="{{blob.y}}" width="130" height="130" viewBox="0 0 200 200">
          <ellipse cx="72" cy="176" rx="17" ry="8" fill="url(#body)" stroke="#3B2A6B" stroke-opacity="0.18" stroke-width="3"/><ellipse cx="128" cy="176" rx="17" ry="8" fill="url(#body)" stroke="#3B2A6B" stroke-opacity="0.18" stroke-width="3"/><ellipse cx="30" cy="132" rx="12" ry="8" transform="rotate(-30 30 132)" fill="url(#body)" stroke="#3B2A6B" stroke-opacity="0.18" stroke-width="3"/><ellipse cx="170" cy="132" rx="12" ry="8" transform="rotate(30 170 132)" fill="url(#body)" stroke="#3B2A6B" stroke-opacity="0.18" stroke-width="3"/><path d="M100 34C136 34 156 60 158 92C160 116 176 130 174 152C172 172 146 178 100 178C54 178 28 172 26 152C24 130 40 116 42 92C44 60 64 34 100 34Z" fill="url(#body)" stroke="#3B2A6B" stroke-opacity="0.18" stroke-width="3"/>
          <ellipse cx="72" cy="62" rx="15" ry="8" fill="#FFFFFF" opacity="0.65" transform="rotate(-25 72 62)"/>
          <sc-if value="{{hatBeret}}" hint-placeholder-val="{{ true }}"><ellipse cx="100" cy="34" rx="46" ry="13" fill="#5B4BD6" transform="rotate(-10 100 34)"/><circle cx="100" cy="20" r="7" fill="#5B4BD6"/></sc-if>
          <sc-if value="{{hatFlowers}}" hint-placeholder-val="{{ false }}"><circle cx="62" cy="46" r="11" fill="#FF8FB1"/><circle cx="100" cy="32" r="11" fill="#FFD66B"/><circle cx="138" cy="46" r="11" fill="#FF8FB1"/><circle cx="81" cy="37" r="9" fill="#FFFFFF"/><circle cx="119" cy="37" r="9" fill="#FFFFFF"/></sc-if>
          <sc-if value="{{faceHappy}}" hint-placeholder-val="{{ true }}"><path d="M66 98Q78 84 90 98M110 98Q122 84 134 98" stroke="#1F1B4D" stroke-width="8" fill="none" stroke-linecap="round"/></sc-if>
          <sc-if value="{{faceLook}}" hint-placeholder-val="{{ false }}"><ellipse cx="78" cy="94" rx="15" ry="17" fill="#FFFFFF" stroke="#1F1B4D" stroke-width="7"/><ellipse cx="122" cy="94" rx="15" ry="17" fill="#FFFFFF" stroke="#1F1B4D" stroke-width="7"/><circle cx="{{eye.lx}}" cy="{{eye.ly}}" r="8" fill="#1F1B4D"/><circle cx="{{eye.rx}}" cy="{{eye.ry}}" r="8" fill="#1F1B4D"/><circle cx="{{eye.lhx}}" cy="{{eye.lhy}}" r="2.6" fill="#FFFFFF"/><circle cx="{{eye.rhx}}" cy="{{eye.rhy}}" r="2.6" fill="#FFFFFF"/></sc-if>
          <sc-if value="{{faceRub}}" hint-placeholder-val="{{ false }}"><path d="M66 86L88 97L66 108M134 86L112 97L134 108" stroke="#1F1B4D" stroke-width="8" fill="none" stroke-linecap="round" stroke-linejoin="round"/></sc-if>
          <sc-if value="{{glasses}}" hint-placeholder-val="{{ false }}"><circle cx="78" cy="96" r="18" fill="none" stroke="#1F1B4D" stroke-width="5"/><circle cx="122" cy="96" r="18" fill="none" stroke="#1F1B4D" stroke-width="5"/><path d="M96 96h8" stroke="#1F1B4D" stroke-width="5"/></sc-if>
          <sc-if value="{{faceCalm}}" hint-placeholder-val="{{ true }}"><path d="M82 122Q100 148 118 122Z" fill="#1F1B4D"/><ellipse cx="58" cy="120" rx="13" ry="8" fill="#FF6F91" opacity="0.45"/><ellipse cx="142" cy="120" rx="13" ry="8" fill="#FF6F91" opacity="0.45"/></sc-if>
          <sc-if value="{{faceRub}}" hint-placeholder-val="{{ false }}"><path d="M78 118Q100 160 122 118Z" fill="#1F1B4D"/><path d="M90 136Q100 146 110 136Q100 132 90 136Z" fill="#FF7A9C"/><ellipse cx="56" cy="120" rx="16" ry="10" fill="#FF6F91" opacity="0.8"/><ellipse cx="144" cy="120" rx="16" ry="10" fill="#FF6F91" opacity="0.8"/></sc-if>
        </svg>
      </g></g>
      <sc-if value="{{rubbed}}" hint-placeholder-val="{{ false }}">
        <sc-for list="{{sparkles}}" as="sp" hint-placeholder-count="7"><svg x="{{sp.x}}" y="{{sp.y}}" width="{{sp.s}}" height="{{sp.s}}" viewBox="0 0 20 20" overflow="visible"><path class="{{sp.cls}}" d="M10 0l2.6 7.4L20 10l-7.4 2.6L10 20l-2.6-7.4L0 10l7.4-2.6z" fill="{{sp.c}}"/></svg></sc-for>
        <sc-for list="{{hearts}}" as="h" hint-placeholder-count="3"><svg x="{{h.x}}" y="{{h.y}}" width="18" height="18" viewBox="0 0 24 24" overflow="visible"><path class="{{h.cls}}" d="M12 7c-3-6-12-3-8 4l8 8 8-8c4-7-5-10-8-4z" fill="#F06FA8"/></svg></sc-for>
      </sc-if>
      <sc-if value="{{petted}}" hint-placeholder-val="{{ false }}"><svg x="{{blob.hx}}" y="{{blob.hy}}" width="26" height="26" viewBox="0 0 24 24"><path d="M12 7c-3-6-12-3-8 4l8 8 8-8c4-7-5-10-8-4z" fill="#F06FA8"/></svg></sc-if>
    </sc-if>
  </svg>

  <sc-if value="{{wStorm}}" hint-placeholder-val="{{ false }}"><div class="roomFlash" style="position:absolute;inset:0;background:#EEF0FF;pointer-events:none"></div></sc-if>

  <!-- top bar: level with glimmering XP, coins, and which floor -->
  <div style="position:absolute;left:16px;right:16px;top:44px;display:flex;justify-content:space-between;align-items:center;gap:10px">
    <button type="button" onClick="{{open.marks}}" aria-label="Level 3, 86 XP to level 4" style="height:48px;display:flex;align-items:center;gap:10px;padding:0 14px 0 6px;border:0;border-radius:24px;background:rgba(255,255,255,0.94);box-shadow:0 6px 18px rgba(31,27,77,0.16);cursor:pointer;font-family:'Nunito',sans-serif">
      <span style="width:36px;height:36px;border-radius:18px;background:#5B4BD6;color:#FFFFFF;display:flex;align-items:center;justify-content:center;font-family:'Fredoka',sans-serif;font-weight:700;font-size:17px;position:relative">3<svg class="tw" aria-hidden="true" width="12" height="12" viewBox="0 0 12 12" style="position:absolute;right:-3px;top:-3px"><path d="M6 0l1.6 4.4L12 6l-4.4 1.6L6 12 4.4 7.6 0 6l4.4-1.6z" fill="#FFD23F"/></svg></span>
      <span style="display:flex;flex-direction:column;align-items:flex-start;gap:4px">
        <span style="font-size:13px;font-weight:800;color:#1F1B4D">86 XP to level 4</span>
        <span style="width:104px;height:9px;border-radius:5px;background:#E6E0FF;overflow:hidden;position:relative;display:block">
          <span style="position:absolute;left:0;top:0;bottom:0;width:45px;border-radius:5px;background:linear-gradient(90deg,#8F7FF0,#5B4BD6 60%,#FFC43D);overflow:hidden;display:block"><span class="glint"></span></span>
        </span>
      </span>
    </button>
    <button type="button" onClick="{{open.shop}}" aria-label="{{coinLabel}}" style="height:48px;display:flex;align-items:center;gap:8px;padding:0 16px 0 8px;border:0;border-radius:24px;background:rgba(255,255,255,0.94);box-shadow:0 6px 18px rgba(31,27,77,0.16);cursor:pointer">
      <span style="width:32px;height:32px;border-radius:16px;background:radial-gradient(circle at 35% 30%,#FFF1B8,#FFC43D 55%,#E59A12);box-shadow:inset 0 0 0 2px #E59A12;position:relative;overflow:hidden;display:flex;align-items:center;justify-content:center;font-family:'Fredoka',sans-serif;font-weight:700;font-size:15px;color:#8A5A0A">B<span class="glint"></span></span>
      <span style="font-family:'Fredoka',sans-serif;font-weight:700;font-size:19px;color:#1F1B4D">{{coins}}</span>
    </button>
  </div>
  <p style="position:absolute;left:0;right:0;top:100px;margin:0;text-align:center"><span style="display:inline-block;padding:4px 12px;border-radius:12px;background:rgba(255,255,255,0.8);font-size:13px;font-weight:800;color:#5E5A80">{{floorName}}</span></p>

  <!-- the two everyday actions -->
  <div style="position:absolute;left:16px;right:16px;bottom:26px;display:flex;gap:10px">
    <button type="button" onClick="{{open.desk}}" style="flex:1;height:54px;border:0;border-radius:20px;background:#5B4BD6;color:#FFFFFF;font-family:'Fredoka',sans-serif;font-weight:600;font-size:17px;cursor:pointer;box-shadow:0 10px 22px rgba(31,27,77,0.3);display:flex;align-items:center;justify-content:center;gap:8px">
      <svg aria-hidden="true" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#FFFFFF" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="13" r="8"/><path d="M12 9v4l2.5 2.5M9 2h6"/></svg>Focus</button>
    <button type="button" onClick="{{open.fridge}}" style="flex:1;height:54px;border:0;border-radius:20px;background:#FFFFFF;color:#1F1B4D;font-family:'Fredoka',sans-serif;font-weight:600;font-size:17px;cursor:pointer;box-shadow:0 10px 22px rgba(31,27,77,0.2);display:flex;align-items:center;justify-content:center;gap:8px">
      <svg aria-hidden="true" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#5B4BD6" stroke-width="2.6" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>Add task</button>
  </div>

@@SHEET@@
</div>
</x-dc>
@@SCRIPT@@
</body>
</html>
