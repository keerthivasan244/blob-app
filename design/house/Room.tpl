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
/* things bought in the shop */
@keyframes swim{0%{transform:translateX(-11px) scaleX(1)}44%{transform:translateX(11px) scaleX(1)}50%{transform:translateX(11px) scaleX(-1)}94%{transform:translateX(-11px) scaleX(-1)}100%{transform:translateX(-11px) scaleX(1)}}
.swim{transform-box:fill-box;transform-origin:center;animation:swim 7s ease-in-out infinite}
@keyframes bub{0%{transform:translateY(0);opacity:0}20%{opacity:1}100%{transform:translateY(-14px);opacity:0}}
.bub{animation:bub 2.4s ease-in infinite}.bub2{animation:bub 2.4s ease-in 1.1s infinite}
@keyframes weed{from{transform:rotate(-5deg)}to{transform:rotate(5deg)}}
.weed{transform-box:fill-box;transform-origin:50% 100%;animation:weed 2.8s ease-in-out infinite alternate}
@keyframes rise{0%,100%{transform:translateY(0)}50%{transform:translateY(-12px)}}
@keyframes sink{0%,100%{transform:translateY(0)}50%{transform:translateY(12px)}}
.rise{animation:rise 6s ease-in-out infinite}.sink{animation:sink 7s ease-in-out infinite}
@keyframes spin{to{transform:rotate(360deg)}}
.spin{transform-box:fill-box;transform-origin:center;animation:spin 1.8s linear infinite}
@keyframes note{0%{transform:translate(0,0);opacity:0}20%{opacity:1}100%{transform:translate(8px,-26px);opacity:0}}
.note1{animation:note 3s ease-out infinite}.note2{animation:note 3s ease-out 1s infinite}.note3{animation:note 3s ease-out 2s infinite}
@keyframes breathe{0%,100%{transform:scale(1,1)}50%{transform:scale(1.02,1.06)}}
.breathe{transform-box:fill-box;transform-origin:50% 100%;animation:breathe 3.4s ease-in-out infinite}
@keyframes tail{0%,70%,100%{transform:rotate(0)}80%{transform:rotate(-10deg)}90%{transform:rotate(6deg)}}
.tail{transform-box:fill-box;transform-origin:0 100%;animation:tail 5s ease-in-out infinite}
@keyframes zz{0%{transform:translate(0,0);opacity:0}25%{opacity:1}100%{transform:translate(6px,-12px);opacity:0}}
.zz{animation:zz 3.4s ease-out infinite}.zz2{animation:zz 3.4s ease-out 1.7s infinite}
@keyframes bal{from{transform:rotate(-2.5deg)}to{transform:rotate(2.5deg)}}
.bal{transform-box:fill-box;transform-origin:30% 100%;animation:bal 3.6s ease-in-out infinite alternate}
@keyframes fresh{0%{transform:scale(.4);opacity:0}25%{transform:scale(1.05);opacity:1}100%{transform:scale(1.25) rotate(20deg);opacity:0}}
.freshRing{transform-box:fill-box;transform-origin:center;animation:fresh 1.3s ease-out 3}
@media (prefers-reduced-motion: reduce){.bob,.tw,.tw2,.tw3,.pulse,.glint,.enterUp,.enterDown,.leaveUp,.leaveDown,.drift1,.drift2,.drift3,.drift4,.fly,.sway,.swayHard,.rainfall,.slide1,.slide2,.slide3,.shake,.tick,.wiggle,.float0,.float1,.float2,.swim,.bub,.bub2,.weed,.rise,.sink,.spin,.note1,.note2,.note3,.breathe,.tail,.zz,.zz2,.bal{animation:none}.flash,.roomFlash{animation:none;opacity:0}}
</style>
</helmet>
<div style="width:390px;height:844px;position:relative;overflow:hidden;background:#3B2F6E">
  <!-- shared paints -->
  <svg width="0" height="0" style="position:absolute" aria-hidden="true">
    <defs>
      @@WP_G@@
      <pattern id="wpSun" width="28" height="28" patternUnits="userSpaceOnUse"><rect width="28" height="28" fill="#FFF7E2"/><rect x="0" width="9" height="28" fill="#FFEEC4"/><circle cx="19" cy="12" r="3" fill="#F8D98A"/><circle cx="19" cy="12" r="1.3" fill="#FFFFFF"/></pattern>
      @@WP_B@@
      <linearGradient id="ceil" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#E9DBC8"/><stop offset="1" stop-color="#F6EDE1"/></linearGradient><linearGradient id="beam" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFE3A3" stop-opacity="0.7"/><stop offset="0.75" stop-color="#FFE3A3" stop-opacity="0.18"/><stop offset="1" stop-color="#FFE3A3" stop-opacity="0"/></linearGradient><radialGradient id="warmth" gradientUnits="userSpaceOnUse" cx="200" cy="260" r="520"><stop offset="0" stop-color="#FFC979" stop-opacity="0.22"/><stop offset="0.55" stop-color="#FFB066" stop-opacity="0.1"/><stop offset="1" stop-color="#7A4320" stop-opacity="0.2"/></radialGradient>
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
      <linearGradient id="wellDown" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#8E7CE0"/><stop offset="0.6" stop-color="#4A3C86"/><stop offset="1" stop-color="#2B2140"/></linearGradient>
      <linearGradient id="holeGrad" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#2B2140"/><stop offset="1" stop-color="#5A4632"/></linearGradient>
      <linearGradient id="gold" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#FFE38A"/><stop offset="0.5" stop-color="#FFC43D"/><stop offset="1" stop-color="#E59A12"/></linearGradient>
      <linearGradient id="quilt" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFC2A4"/><stop offset="1" stop-color="#FF9F7A"/></linearGradient>
      <radialGradient id="glow" cx="50%" cy="50%" r="50%"><stop offset="0" stop-color="#FFE38A" stop-opacity="0.95"/><stop offset="1" stop-color="#FFE38A" stop-opacity="0"/></radialGradient>
      <radialGradient id="jarGlow" cx="50%" cy="50%" r="50%"><stop offset="0" stop-color="#FFF2A8" stop-opacity="1"/><stop offset="1" stop-color="#FFD54A" stop-opacity="0"/></radialGradient>
      <radialGradient id="rug" cx="50%" cy="45%" r="60%"><stop offset="0" stop-color="#F6EEDF"/><stop offset="1" stop-color="#E7DAC3"/></radialGradient>
      <radialGradient id="rugB" cx="50%" cy="45%" r="60%"><stop offset="0" stop-color="#FFEDE4"/><stop offset="1" stop-color="#FFD4C2"/></radialGradient>
      <radialGradient id="body" cx="36%" cy="26%" r="78%"><stop offset="0" stop-color="{{col.light}}"/><stop offset="0.55" stop-color="{{col.main}}" stop-opacity="0.92"/><stop offset="1" stop-color="{{col.main}}"/></radialGradient><linearGradient id="bodyShade" x1="0" y1="0" x2="0" y2="1"><stop offset="0.4" stop-color="#2A1C6B" stop-opacity="0"/><stop offset="1" stop-color="#2A1C6B" stop-opacity="0.38"/></linearGradient><linearGradient id="bodyRim" x1="0.2" y1="0.2" x2="0.85" y2="1"><stop offset="0.6" stop-color="#FFFFFF" stop-opacity="0"/><stop offset="1" stop-color="#FFFFFF" stop-opacity="0.32"/></linearGradient><radialGradient id="bodyGloss" cx="50%" cy="50%" r="50%"><stop offset="0" stop-color="#FFFFFF" stop-opacity="0.95"/><stop offset="1" stop-color="#FFFFFF" stop-opacity="0"/></radialGradient><clipPath id="mochiClip"><path d="M100 42C158 42 183 92 182 136C181 168 166 178 100 178C34 178 19 168 18 136C17 92 42 42 100 42Z"/></clipPath>
      <radialGradient id="piggy" cx="40%" cy="35%" r="70%"><stop offset="0" stop-color="#FFD3E0"/><stop offset="1" stop-color="#F59AB8"/></radialGradient>
    </defs>
  </svg>

  <!-- ===================== GROUND FLOOR ===================== -->
  <sc-if value="{{ground}}" hint-placeholder-val="{{ @@GROUND_DEFAULT@@ }}">
  <div class="{{groundAnim}}" style="position:absolute;left:0;top:0;width:390px;height:844px">
    <svg width="390" height="844" viewBox="0 0 390 844" role="img" class="{{shake}}" aria-label="Inside Mochi's house, ground floor: the first steps of the stairs up through a doorway on the left, a clock, a curtained window, a shelf with a firefly jar, a mailbox, a long desk with a lamp, a candle and a piggy bank, a fridge on the right wall, a rug and a big plant" style="position:absolute;left:0;top:0">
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


      <!-- window: the live view outside (moves; rains and storms with your weather) -->
      <rect x="146" y="148" width="104" height="146" rx="5" fill="#FFFFFF" stroke="#D9CCF7" stroke-width="2"/><rect x="153" y="155" width="90" height="132" fill="#E6DEFA"/><clipPath id="winG"><rect x="155.5" y="165.5" width="84.6" height="121.5"/></clipPath><g clip-path="url(#winG)"><sc-if value="{{wSun}}" hint-placeholder-val="{{ true }}"><rect x="155.5" y="165.5" width="84.6" height="121.5" fill="url(#skyDay)"/><circle class="pulse" cx="218.1" cy="189.8" r="16.9" fill="#FFE9A8" opacity="0.5"/><circle cx="218.1" cy="189.8" r="8.5" fill="#FFD66B"/></sc-if><sc-if value="{{wRain}}" hint-placeholder-val="{{ false }}"><rect x="155.5" y="165.5" width="84.6" height="121.5" fill="url(#skyRain)"/></sc-if><sc-if value="{{wStorm}}" hint-placeholder-val="{{ false }}"><rect x="155.5" y="165.5" width="84.6" height="121.5" fill="url(#skyStorm)"/><rect class="flash" x="155.5" y="165.5" width="84.6" height="121.5" fill="#E9E6FF"/><path class="flash" d="M186.0 165.5 l-6 31.6 h7 l-9 36.4 l16 -43.7 h-7 l6 -24.3z" fill="#FFF6C8"/></sc-if><sc-if value="{{wNight}}" hint-placeholder-val="{{ false }}"><rect x="155.5" y="165.5" width="84.6" height="121.5" fill="url(#skyNight)"/><circle cx="216.4" cy="189.8" r="8.5" fill="#FFF4CC"/><circle cx="220.6" cy="187.3" r="7.6" fill="#26245E"/><g class="tw" fill="#FFFFFF"><circle cx="167.3" cy="180.1" r="1.4"/><circle cx="189.3" cy="201.9" r="1.1"/></g><g class="tw2" fill="#FFFFFF"><circle cx="180.9" cy="177.7" r="1"/><circle cx="202.0" cy="216.5" r="1.3"/></g></sc-if><sc-if value="{{wSun}}" hint-placeholder-val="{{ true }}"><g class="drift1"><g opacity="0.95" fill="#FFFFFF"><ellipse cx="145.5" cy="201.9" rx="14.8" ry="6.3"/><circle cx="139.2" cy="197.7" r="6.3"/><circle cx="149.7" cy="195.6" r="7.9"/></g></g><g class="drift2"><g opacity="0.85" fill="#FFFFFF"><ellipse cx="115.5" cy="183.7" rx="10.8" ry="4.6"/><circle cx="110.9" cy="180.6" r="4.6"/><circle cx="118.6" cy="179.1" r="5.8"/></g></g><g class="fly"><path d="M135.5 214.1q3-3 6 0q3-3 6 0" stroke="#4E4A70" stroke-width="1.4" fill="none" stroke-linecap="round"/></g></sc-if><sc-if value="{{wet}}" hint-placeholder-val="{{ false }}"><g class="drift3"><g opacity="0.95" fill="#8E96B0"><ellipse cx="135.5" cy="184.9" rx="16.9" ry="7.3"/><circle cx="128.2" cy="180.1" r="7.3"/><circle cx="140.3" cy="177.7" r="9.1"/></g></g><g class="drift4"><g opacity="0.9" fill="#A6ADC4"><ellipse cx="105.5" cy="201.9" rx="13.9" ry="6.0"/><circle cx="99.5" cy="198.0" r="6.0"/><circle cx="109.5" cy="196.0" r="7.5"/></g></g><g class="drift1"><g opacity="0.9" fill="#7D85A0"><ellipse cx="180.9" cy="175.2" rx="15.8" ry="6.8"/><circle cx="174.1" cy="170.7" r="6.8"/><circle cx="185.4" cy="168.5" r="8.5"/></g></g></sc-if><sc-if value="{{wNight}}" hint-placeholder-val="{{ false }}"><g class="drift2"><g opacity="0.8" fill="#4A4690"><ellipse cx="125.5" cy="208.0" rx="13.2" ry="5.6"/><circle cx="119.9" cy="204.3" r="5.6"/><circle cx="129.3" cy="202.4" r="7.0"/></g></g></sc-if><path d="M155.5 253.0C176.7 243.3 197.8 246.9 208.0 251.8S231.6 244.5 240.1 249.3V287.0H155.5Z" fill="{{hillFar}}"/><path d="M155.5 265.1C180.9 255.4 206.3 260.3 240.1 257.8V287.0H155.5Z" fill="{{hillNear}}"/><g class="{{swayClass}}"><path d="M174.3 256.6h3l-0.6 -17.5h-1.8z" fill="#7A5134"/><ellipse cx="175.8" cy="232.5" rx="8.5" ry="13.2" fill="{{treeCol}}"/><ellipse cx="172.4" cy="229.4" rx="4.2" ry="7.0" fill="#FFFFFF" opacity="0.12"/></g><sc-if value="{{wet}}" hint-placeholder-val="{{ false }}"><g class="rainfall"><path d="M141.5 125.5l-2.4 8 M145.0 145.5l-2.4 8 M141.5 165.5l-2.4 8 M145.0 185.5l-2.4 8 M141.5 205.5l-2.4 8 M145.0 225.5l-2.4 8 M141.5 245.5l-2.4 8 M145.0 265.5l-2.4 8 M141.5 285.5l-2.4 8 M148.5 125.5l-2.4 8 M152.0 145.5l-2.4 8 M148.5 165.5l-2.4 8 M152.0 185.5l-2.4 8 M148.5 205.5l-2.4 8 M152.0 225.5l-2.4 8 M148.5 245.5l-2.4 8 M152.0 265.5l-2.4 8 M148.5 285.5l-2.4 8 M155.5 125.5l-2.4 8 M159.0 145.5l-2.4 8 M155.5 165.5l-2.4 8 M159.0 185.5l-2.4 8 M155.5 205.5l-2.4 8 M159.0 225.5l-2.4 8 M155.5 245.5l-2.4 8 M159.0 265.5l-2.4 8 M155.5 285.5l-2.4 8 M162.5 125.5l-2.4 8 M166.0 145.5l-2.4 8 M162.5 165.5l-2.4 8 M166.0 185.5l-2.4 8 M162.5 205.5l-2.4 8 M166.0 225.5l-2.4 8 M162.5 245.5l-2.4 8 M166.0 265.5l-2.4 8 M162.5 285.5l-2.4 8 M169.5 125.5l-2.4 8 M173.0 145.5l-2.4 8 M169.5 165.5l-2.4 8 M173.0 185.5l-2.4 8 M169.5 205.5l-2.4 8 M173.0 225.5l-2.4 8 M169.5 245.5l-2.4 8 M173.0 265.5l-2.4 8 M169.5 285.5l-2.4 8 M176.5 125.5l-2.4 8 M180.0 145.5l-2.4 8 M176.5 165.5l-2.4 8 M180.0 185.5l-2.4 8 M176.5 205.5l-2.4 8 M180.0 225.5l-2.4 8 M176.5 245.5l-2.4 8 M180.0 265.5l-2.4 8 M176.5 285.5l-2.4 8 M183.5 125.5l-2.4 8 M187.0 145.5l-2.4 8 M183.5 165.5l-2.4 8 M187.0 185.5l-2.4 8 M183.5 205.5l-2.4 8 M187.0 225.5l-2.4 8 M183.5 245.5l-2.4 8 M187.0 265.5l-2.4 8 M183.5 285.5l-2.4 8 M190.5 125.5l-2.4 8 M194.0 145.5l-2.4 8 M190.5 165.5l-2.4 8 M194.0 185.5l-2.4 8 M190.5 205.5l-2.4 8 M194.0 225.5l-2.4 8 M190.5 245.5l-2.4 8 M194.0 265.5l-2.4 8 M190.5 285.5l-2.4 8 M197.5 125.5l-2.4 8 M201.0 145.5l-2.4 8 M197.5 165.5l-2.4 8 M201.0 185.5l-2.4 8 M197.5 205.5l-2.4 8 M201.0 225.5l-2.4 8 M197.5 245.5l-2.4 8 M201.0 265.5l-2.4 8 M197.5 285.5l-2.4 8 M204.5 125.5l-2.4 8 M208.0 145.5l-2.4 8 M204.5 165.5l-2.4 8 M208.0 185.5l-2.4 8 M204.5 205.5l-2.4 8 M208.0 225.5l-2.4 8 M204.5 245.5l-2.4 8 M208.0 265.5l-2.4 8 M204.5 285.5l-2.4 8 M211.5 125.5l-2.4 8 M215.0 145.5l-2.4 8 M211.5 165.5l-2.4 8 M215.0 185.5l-2.4 8 M211.5 205.5l-2.4 8 M215.0 225.5l-2.4 8 M211.5 245.5l-2.4 8 M215.0 265.5l-2.4 8 M211.5 285.5l-2.4 8 M218.5 125.5l-2.4 8 M222.0 145.5l-2.4 8 M218.5 165.5l-2.4 8 M222.0 185.5l-2.4 8 M218.5 205.5l-2.4 8 M222.0 225.5l-2.4 8 M218.5 245.5l-2.4 8 M222.0 265.5l-2.4 8 M218.5 285.5l-2.4 8 M225.5 125.5l-2.4 8 M229.0 145.5l-2.4 8 M225.5 165.5l-2.4 8 M229.0 185.5l-2.4 8 M225.5 205.5l-2.4 8 M229.0 225.5l-2.4 8 M225.5 245.5l-2.4 8 M229.0 265.5l-2.4 8 M225.5 285.5l-2.4 8 M232.5 125.5l-2.4 8 M236.0 145.5l-2.4 8 M232.5 165.5l-2.4 8 M236.0 185.5l-2.4 8 M232.5 205.5l-2.4 8 M236.0 225.5l-2.4 8 M232.5 245.5l-2.4 8 M236.0 265.5l-2.4 8 M232.5 285.5l-2.4 8 M239.5 125.5l-2.4 8 M243.0 145.5l-2.4 8 M239.5 165.5l-2.4 8 M243.0 185.5l-2.4 8 M239.5 205.5l-2.4 8 M243.0 225.5l-2.4 8 M239.5 245.5l-2.4 8 M243.0 265.5l-2.4 8 M239.5 285.5l-2.4 8 M246.5 125.5l-2.4 8 M250.0 145.5l-2.4 8 M246.5 165.5l-2.4 8 M250.0 185.5l-2.4 8 M246.5 205.5l-2.4 8 M250.0 225.5l-2.4 8 M246.5 245.5l-2.4 8 M250.0 265.5l-2.4 8 M246.5 285.5l-2.4 8 M253.5 125.5l-2.4 8 M257.0 145.5l-2.4 8 M253.5 165.5l-2.4 8 M257.0 185.5l-2.4 8 M253.5 205.5l-2.4 8 M257.0 225.5l-2.4 8 M253.5 245.5l-2.4 8 M257.0 265.5l-2.4 8 M253.5 285.5l-2.4 8" stroke="#DDE6FF" stroke-opacity="0.75" stroke-width="1.1" stroke-linecap="round"/></g><g fill="#EAF0FF" opacity="0.8"><ellipse class="slide1" cx="172.4" cy="189.8" rx="1.6" ry="2.2"/><ellipse class="slide2" cx="211.3" cy="180.1" rx="1.4" ry="2"/><ellipse class="slide3" cx="193.6" cy="226.2" rx="1.5" ry="2.1"/><circle cx="224.9" cy="238.4" r="1.2"/><circle cx="165.7" cy="250.6" r="1"/></g></sc-if></g><path d="M162.3 232.3L191.0 167.5h8.5L165.7 253.0z" fill="#FFFFFF" opacity="0.14"/><polygon points="153,155 155.5,165.5 155.5,287 153,287" fill="#EDE6FC"/><polygon points="243,155 240.1,165.5 240.1,287 243,287" fill="#E2D9F7"/><polygon points="153,155 243,155 240.1,165.5 155.5,165.5" fill="#D8CDF3"/><path d="M197.8 165.5V287M155.5 223.8H240.1" stroke="#FFFFFF" stroke-width="4.5"/><path d="M200.0 165.5V287M155.5 226.0H240.1" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="1.2"/><rect x="138" y="288" width="120" height="8" rx="2" fill="#FFFFFF" stroke="#D9CCF7" stroke-width="1.5"/><rect x="140" y="296" width="116" height="3" fill="#F1ECFD"/><path d="M142 300h112" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="4"/><path d="M128 142H268" stroke="#A86A43" stroke-width="4" stroke-linecap="round"/><circle cx="127" cy="142" r="4.5" fill="#8A5634"/><circle cx="269" cy="142" r="4.5" fill="#8A5634"/><path d="M132 144H156C154 204 160 254 152 266C150 284 154 298 158 318H134C136 264 130 204 132 144Z" fill="url(#curtain)"/><path d="M139.2 146C140.7 204 137.7 264 140.2 316" stroke="#E2648C" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><path d="M146.9 146C148.4 204 145.4 264 147.9 316" stroke="#E2648C" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><circle cx="135.6" cy="143" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="144.0" cy="143" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="152.4" cy="143" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><path d="M264 144H240C242 204 236 254 244 266C246 284 242 298 238 318H262C260 264 266 204 264 144Z" fill="url(#curtain)"/><path d="M247.2 146C248.7 204 245.7 264 248.2 316" stroke="#E2648C" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><path d="M254.9 146C256.4 204 253.4 264 255.9 316" stroke="#E2648C" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><circle cx="243.6" cy="143" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="252.0" cy="143" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="260.4" cy="143" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/>
      <!-- wall clock (left of the window) -->
      <g transform="translate(-173 -6)"><circle cx="285" cy="196" r="17" fill="#FFFFFF" stroke="#A86A43" stroke-width="3"/><circle cx="286" cy="198" r="17" fill="none" stroke="#3B2A6B" stroke-opacity="0.1" stroke-width="2"/><path d="M285 181v3" transform="rotate(0 285 196)" stroke="#5E5A80" stroke-width="1.8"/><path d="M285 181v3" transform="rotate(30 285 196)" stroke="#5E5A80" stroke-width="1"/><path d="M285 181v3" transform="rotate(60 285 196)" stroke="#5E5A80" stroke-width="1"/><path d="M285 181v3" transform="rotate(90 285 196)" stroke="#5E5A80" stroke-width="1.8"/><path d="M285 181v3" transform="rotate(120 285 196)" stroke="#5E5A80" stroke-width="1"/><path d="M285 181v3" transform="rotate(150 285 196)" stroke="#5E5A80" stroke-width="1"/><path d="M285 181v3" transform="rotate(180 285 196)" stroke="#5E5A80" stroke-width="1.8"/><path d="M285 181v3" transform="rotate(210 285 196)" stroke="#5E5A80" stroke-width="1"/><path d="M285 181v3" transform="rotate(240 285 196)" stroke="#5E5A80" stroke-width="1"/><path d="M285 181v3" transform="rotate(270 285 196)" stroke="#5E5A80" stroke-width="1.8"/><path d="M285 181v3" transform="rotate(300 285 196)" stroke="#5E5A80" stroke-width="1"/><path d="M285 181v3" transform="rotate(330 285 196)" stroke="#5E5A80" stroke-width="1"/><path id="clockH" d="M285 196V186" stroke="#1F1B4D" stroke-width="2.2" stroke-linecap="round" transform="rotate(120 285 196)"/><path id="clockM" d="M285 196V183" stroke="#1F1B4D" stroke-width="1.6" stroke-linecap="round" transform="rotate(72 285 196)"/><path id="clockS" d="M285 198V182" stroke="#F06FA8" stroke-width="1" transform="rotate(0 285 196)"/><circle cx="285" cy="196" r="1.8" fill="#1F1B4D"/></g>


      <!-- shelf: the firefly jar (today's numbers), glimmering -->
      <path d="M262 256h44v7h-44z" fill="url(#woodH)" stroke="#A86A43" stroke-width="1"/>
      <path d="M266 263l4 8M300 263l-4 8" stroke="#A86A43" stroke-width="2.5"/>
      <path d="M262 266h44" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="5"/>
      <g transform="translate(8 0)">
      <circle class="pulse" cx="276" cy="238" r="22" fill="url(#jarGlow)"/>
      <rect x="265" y="222" width="22" height="34" rx="7" fill="#FFF8D6" fill-opacity="0.55" stroke="#C9B8F2" stroke-width="2"/>
      <rect x="267" y="217" width="18" height="7" rx="2" fill="#C9865B" stroke="#8A5634"/>
      <g class="tw" fill="#FFD23F"><circle cx="271" cy="248" r="2.4"/><circle cx="281" cy="240" r="2.2"/></g>
      <g class="tw2" fill="#FFE98A"><circle cx="277" cy="250" r="2.2"/><circle cx="272" cy="235" r="2"/></g>
      <g class="tw3" fill="#FFC43D"><circle cx="282" cy="249" r="2"/><circle cx="276" cy="231" r="1.8"/></g>
      <path class="tw2" d="M292 214l1.4 3.2 3.2 1.4-3.2 1.4-1.4 3.2-1.4-3.2-3.2-1.4 3.2-1.4z" fill="#FFD23F"/>
      </g>
      <!-- hourglass on its own little shelf, under the clock -->
      <path d="M94 282h36v6h-36z" fill="url(#woodH)" stroke="#A86A43" stroke-width="1"/><path d="M98 288l3 6M126 288l-3 6" stroke="#A86A43" stroke-width="2.2"/><path d="M94 291h36" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="4"/>
      <g transform="translate(-186 26)">
      <path d="M290 226h16M290 256h16" stroke="#8A5634" stroke-width="3" stroke-linecap="round"/>
      <path d="M292 228c0 9 12 9 12 13s-12 5-12 13h12c0-8-12-8-12-13s12-4 12-13z" fill="#FFFFFF" fill-opacity="0.75" stroke="#B9ABF7" stroke-width="1.5"/>
      <path d="M294 254c1.5-4 6.5-4 8 0z" fill="#F5BF3C"/><path d="M295.5 233h5l-2.5 3.5z" fill="#F5BF3C"/>
      </g>

      @@SHOP_G_WALL@@

      <!-- mailbox -->
      <rect x="176" y="322" width="40" height="28" rx="9" fill="#7F8E5F" stroke="#5E6B47" stroke-width="1.5"/>
      <rect x="182" y="331" width="28" height="4" rx="2" fill="#4E5A3B"/>
      <path d="M186 322l6-8 6 8" fill="#FFFBF3" stroke="#E2D2BD"/>
      <rect x="214" y="312" width="4" height="18" fill="#8A5634"/><rect x="214" y="312" width="11" height="7" fill="#C27A3E"/>
      <path d="M178 352h36" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="4"/>

      <!-- growth marks on the corner -->
      @@MARKS@@

      <!-- fridge with task notes -->
      @@FRIDGE@@
      <sc-for list="{{notes}}" as="n" hint-placeholder-count="4">
        <sc-if value="{{n.todo}}" hint-placeholder-val="{{ true }}"><polygon points="{{n.pts}}" fill="{{n.fill}}" stroke="#3B2A6B" stroke-opacity="0.25"/><circle cx="{{n.px}}" cy="{{n.py}}" r="2.2" fill="#F06FA8"/></sc-if>
        <sc-if value="{{n.done}}" hint-placeholder-val="{{ false }}">
          <g transform="{{n.tf}}"><path d="M10 1l2.6 5.4 5.9.7-4.4 4 1.2 5.9L10 14.1 4.7 17l1.2-5.9-4.4-4 5.9-.7z" transform="scale(0.75)" fill="url(#gold)" stroke="#C98A12" stroke-width="1"/></g>
        </sc-if>
      </sc-for>

      @@SHOP_G_FRIDGE@@

      <!-- rug -->
      <g transform="translate(0 -40)"><ellipse cx="215" cy="700" rx="124" ry="34" fill="#3B2A6B" opacity="0.1"/>
      <ellipse cx="215" cy="696" rx="122" ry="32" fill="#A9B68A" stroke="#8D9B6C" stroke-width="2"/><ellipse cx="215" cy="696" rx="110" ry="28" fill="url(#rug)"/>
      <ellipse cx="215" cy="696" rx="88" ry="21" fill="none" stroke="#B9C59B" stroke-width="7"/><ellipse cx="215" cy="696" rx="56" ry="13" fill="none" stroke="#D3DABD" stroke-width="5"/>
      <sc-if value="{{hasStarRug}}" hint-placeholder-val="{{ false }}"><g fill="#FFD66B"><path d="M150 690l2 4 4 1-4 1-2 4-2-4-4-1 4-1z"/><path d="M280 700l2 4 4 1-4 1-2 4-2-4-4-1 4-1z"/><path d="M214 714l2 4 4 1-4 1-2 4-2-4-4-1 4-1z"/><path d="M246 680l2 4 4 1-4 1-2 4-2-4-4-1 4-1z"/></g></sc-if></g>

      <!-- sunlight from the window, projected onto the floor -->
      <sc-if value="{{wSun}}" hint-placeholder-val="{{ true }}"><g fill="#FFF3C4" opacity="0.38"><polygon points="132.7,612.0 195.7,612.0 195.9,654.5 123.3,654.5"/><polygon points="203.2,612.0 266.3,612.0 277.0,654.5 204.4,654.5"/><polygon points="122.2,659.3 195.9,659.3 196.0,718.7 109.1,718.7"/><polygon points="204.5,659.3 278.2,659.3 293.2,718.7 206.3,718.7"/></g></sc-if>

      <!-- desk: lamp, piggy bank, candle (drawn in the room's perspective) -->
      @@DESK@@
      <g transform="translate(-60 2.2)"><sc-if value="{{lampOn}}" hint-placeholder-val="{{ false }}"><ellipse cx="226" cy="446" rx="50" ry="32" fill="url(#glow)"/></sc-if>
      <path d="M210 454l-8-34 20-11" stroke="#4E4A70" stroke-width="3.5" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
      <ellipse cx="210" cy="455" rx="13" ry="3.5" fill="#4E4A70"/>
      <path d="M214 400l17-5 13 17-28 7z" fill="#7F8E5F" stroke="#5E6B47" stroke-width="1.5" stroke-linejoin="round"/><path d="M216 418l28-7" stroke="#FFE7B0" stroke-width="2.5" stroke-linecap="round"/></g>
      <g transform="translate(17 3.4)">
      <ellipse cx="258" cy="455" rx="18" ry="3" fill="#3B2A6B" opacity="0.18"/>
      <ellipse cx="258" cy="440" rx="17" ry="13" fill="url(#piggy)" stroke="#D97399" stroke-width="1.5"/>
      <ellipse cx="274" cy="441" rx="5" ry="4.5" fill="#FF9AB8" stroke="#D97399"/><circle cx="273" cy="440" r="0.9" fill="#A0294F"/><circle cx="275.5" cy="440" r="0.9" fill="#A0294F"/>
      <path d="M262 428l4-7 3 8z" fill="#F59AB8" stroke="#D97399"/><circle cx="266" cy="436" r="1.6" fill="#1F1B4D"/>
      <path d="M252 428h10" stroke="#A0294F" stroke-width="2" stroke-linecap="round"/>
      <path d="M248 451v4M266 451v4" stroke="#D97399" stroke-width="3" stroke-linecap="round"/>
      <circle class="tw" cx="257" cy="420" r="5" fill="url(#gold)" stroke="#C98A12"/></g>
      <g transform="translate(-78 6)">
      <rect x="301" y="430" width="11" height="20" rx="2" fill="#FFFFFF" stroke="#D9CCF7" stroke-width="1.5"/>
      <ellipse cx="306" cy="451" rx="10" ry="2.5" fill="#B9ABF7"/>
      <circle class="pulse" cx="306" cy="421" r="9" fill="url(#glow)"/>
      <ellipse cx="306" cy="422" rx="3.5" ry="6" fill="#FFB347"/><ellipse cx="306" cy="423.5" rx="1.6" ry="3" fill="#FFE38A"/></g>

      @@SHOP_G_DESK@@

      <!-- spare chair: co-focus -->
      <polygon points="190.4,548.5 236.4,548.5 242.4,573.2 188.6,573.2" fill="#3B2A6B" opacity="0.14"/><rect x="193.7" y="518.6" width="5" height="29.9" rx="2" fill="#4A3BB8"/><rect x="228.2" y="518.6" width="5" height="29.9" rx="2" fill="#4A3BB8"/><polygon points="192.7,511.7 234.1,511.7 237.8,529.1 192.5,529.1" fill="#8E7CF0" stroke="#6A57DE" stroke-width="1.5" stroke-linejoin="round"/><polygon points="192.5,529.1 237.8,529.1 237.8,536.6 192.5,536.6" fill="#6A57DE" /><rect x="193.3" y="468.6" width="6" height="100.8" rx="2.5" fill="#5B4BD6"/><rect x="194.3" y="470.6" width="1.6" height="96.8" rx="0.8" fill="#8E7CF0"/><rect x="231.1" y="468.6" width="6" height="100.8" rx="2.5" fill="#5B4BD6"/><rect x="232.1" y="470.6" width="1.6" height="96.8" rx="0.8" fill="#8E7CF0"/><rect x="193.7" y="468.6" width="42.9" height="15.1" rx="5" fill="#7A68E8" stroke="#5B4BD6" stroke-width="1.5"/><path d="M198.7 472.1H231.6" stroke="#A797F5" stroke-width="1.6" stroke-linecap="round"/><rect x="205.1" y="483.7" width="5" height="42.9" rx="2" fill="#6A57DE"/><rect x="220.2" y="483.7" width="5" height="42.9" rx="2" fill="#6A57DE"/>
      <!-- stairs up (tap to go upstairs). Drawn after the desk and chair: the stairs are nearer to us,
           and Mochi climbs them in front of the desk, between the steps and the railing. -->
      @@STAIRWELL@@
      @@STAIRS_UP@@
      <!-- a big potted plant in the front corner -->
      <ellipse cx="350" cy="770" rx="34" ry="7" fill="#3B2A6B" opacity="0.16"/>
      <g class="sway">
        <path d="M350 724C346 700 338 680 326 664" stroke="#3A9566" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M352 724C356 696 364 676 378 660" stroke="#3A9566" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M350 724C350 694 350 668 352 640" stroke="#3A9566" stroke-width="3" fill="none" stroke-linecap="round"/>
        <path d="M326 664c-22-4-30-22-26-30 18 0 28 14 26 30z" fill="#4FB37E" stroke="#3A9566" stroke-width="1.2"/><path d="M378 660c20-6 26-24 21-31-17 2-25 16-21 31z" fill="#5DC18C" stroke="#3A9566" stroke-width="1.2"/>
        <path d="M352 640c-14-10-14-30-6-36 12 6 14 24 6 36z" fill="#5DC18C" stroke="#3A9566" stroke-width="1.2"/><path d="M352 640c14-10 18-28 10-35-12 6-16 23-10 35z" fill="#4FB37E" stroke="#3A9566" stroke-width="1.2"/>
        <path d="M340 690c-18 2-28-10-26-18 14-4 26 4 26 18z" fill="#5DC18C" stroke="#3A9566" stroke-width="1.2"/><path d="M362 688c16 4 28-6 27-14-13-5-26 2-27 14z" fill="#4FB37E" stroke="#3A9566" stroke-width="1.2"/>
        <path d="M324 650c-8-6-12-12-14-18" stroke="#FFFFFF" stroke-opacity="0.5" stroke-width="1.5" fill="none"/>
      </g>
      <path d="M324 722h52l-6 46h-40z" fill="#A9A498" stroke="#878275" stroke-width="1.5" stroke-linejoin="round"/><rect x="320" y="716" width="60" height="10" rx="4" fill="#9A9588"/><rect x="345" y="738" width="10" height="8" rx="1.5" fill="#F2C14E" stroke="#B88A1C"/><path d="M330 740h40" stroke="#FFFFFF" stroke-opacity="0.35" stroke-width="3"/>

      @@SHOP_G_FRONT@@

      <sc-if value="{{wSun}}" hint-placeholder-val="{{ true }}"><g style="mix-blend-mode:screen" opacity="0.9"><polygon points="150,160 196,160 110,640 -10,640" fill="url(#beam)"/><polygon points="204,160 246,160 196,640 120,640" fill="url(#beam)" opacity="0.75"/></g></sc-if>
      <rect width="390" height="844" fill="url(#warmth)" style="pointer-events:none"/>
<sc-if value="{{wRain}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#4E5E80" opacity="0.14"/></sc-if><sc-if value="{{wStorm}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#262C4E" opacity="0.24"/></sc-if><sc-if value="{{night}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#1A1545" opacity="0.36"/><circle cx="156" cy="470" r="32" fill="url(#glow)"/><ellipse cx="222" cy="448" rx="54" ry="34" fill="url(#glow)"/></sc-if>
      @@SHOP_G_GLOW@@
    </svg>

    <div onPointerDown="{{look.down}}" onPointerMove="{{look.move}}" onPointerUp="{{look.up}}" onPointerCancel="{{look.up}}" style="position:absolute;inset:0;touch-action:none"></div>
    <button type="button" class="hot" onClick="{{goUp}}" aria-label="Stairs: go upstairs" data-clip="poly:0,214 46,240 46,438 100,460 106,470 106,670 0,670" style="left:0;top:296px;width:112px;height:352px"></button>
    <button type="button" class="hot" onClick="{{open.window}}" aria-label="Window: weather" data-clip="poly:124,124 282,124 274,324 126,324" style="left:142px;top:144px;width:112px;height:152px"></button>
    <button type="button" class="hot" onClick="{{open.jar}}" aria-label="Firefly jar: today's numbers" data-clip="poly:272,208 314,208 314,258 272,258" style="left:262px;top:198px;width:50px;height:78px"></button>
    <button type="button" class="hot" onClick="{{open.mailbox}}" aria-label="Mailbox: friends" data-clip="poly:172,304 232,304 232,360 172,360" style="left:166px;top:302px;width:64px;height:60px"></button>
    <button type="button" class="hot" onClick="{{open.desk}}" aria-label="Desk: focus" data-clip="poly:120,400 188,400 188,440 220,440 220,426 246,426 246,464 330,464 330,578 116,578 116,464 120,464" style="left:120px;top:382px;width:130px;height:160px"></button>
    <button type="button" class="hot" onClick="{{open.piggy}}" aria-label="Piggy bank: shop" data-clip="ellipse:281,449,24,26" style="left:252px;top:392px;width:64px;height:82px"></button>
    <button type="button" class="hot" onClick="{{open.fridge}}" aria-label="Fridge: tasks" data-clip="poly:338,288 390,262 390,622 338,622" style="left:330px;top:280px;width:58px;height:360px"></button>
    <sc-if value="{{onFloor}}" hint-placeholder-val="{{ true }}"><button type="button" class="hot" onClick="{{blobTap}}" onPointerDown="{{rub.down}}" onPointerMove="{{rub.move}}" onPointerUp="{{rub.up}}" onPointerCancel="{{rub.up}}" aria-label="{{blobLabel}}" data-clip="ellipse:217,617,56,53" style="left:160px;top:563px;width:114px;height:108px;touch-action:none"></button></sc-if>
  </div>
  </sc-if>

  <!-- ===================== FIRST FLOOR ===================== -->
  <sc-if value="{{upstairs}}" hint-placeholder-val="{{ @@UP_DEFAULT@@ }}">
  <div class="{{upAnim}}" style="position:absolute;left:0;top:0;width:390px;height:844px">
    <svg width="390" height="844" viewBox="0 0 390 844" role="img" class="{{shake}}" aria-label="Inside Mochi's house, first floor: a doorway on the left where the stairs come up, an app locker, a calendar, a window, the bed, a wardrobe on the right wall, an egg and a toolbox" style="position:absolute;left:0;top:0">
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
      <rect x="150" y="156" width="54" height="14" rx="6" fill="#C97B52"/><rect x="150" y="163" width="54" height="7" fill="#C97B52"/>
      <circle cx="163" cy="154" r="2.6" fill="#4535B8"/><circle cx="191" cy="154" r="2.6" fill="#4535B8"/>
      <g fill="#D9785A"><path d="M160 181c-2-3-5-1-3.5 2l3.5 3.5 3.5-3.5c1.5-3-1.5-5-3.5-2z"/><path d="M172 181c-2-3-5-1-3.5 2l3.5 3.5 3.5-3.5c1.5-3-1.5-5-3.5-2z"/><path d="M184 181c-2-3-5-1-3.5 2l3.5 3.5 3.5-3.5c1.5-3-1.5-5-3.5-2z"/><path d="M196 181c-2-3-5-1-3.5 2l3.5 3.5 3.5-3.5c1.5-3-1.5-5-3.5-2z"/><path d="M160 195c-2-3-5-1-3.5 2l3.5 3.5 3.5-3.5c1.5-3-1.5-5-3.5-2z"/></g>
      <g fill="#EEE8FF"><rect x="169" y="193" width="6" height="6" rx="1.5"/><rect x="181" y="193" width="6" height="6" rx="1.5"/><rect x="193" y="193" width="6" height="6" rx="1.5"/></g>

      @@SHOP_F_WALL@@

      <!-- window: the live view outside -->
      <rect x="220" y="150" width="76" height="90" rx="5" fill="#FFFFFF" stroke="#E2D6FA" stroke-width="2"/><rect x="226" y="156" width="64" height="78" fill="#E6DEFA"/><clipPath id="winF"><rect x="226" y="164.7" width="59.2" height="69.3"/></clipPath><g clip-path="url(#winF)"><sc-if value="{{wSun}}" hint-placeholder-val="{{ true }}"><rect x="226" y="164.7" width="59.2" height="69.3" fill="url(#skyDay)"/><circle class="pulse" cx="269.8" cy="178.6" r="11.8" fill="#FFE9A8" opacity="0.5"/><circle cx="269.8" cy="178.6" r="5.9" fill="#FFD66B"/></sc-if><sc-if value="{{wRain}}" hint-placeholder-val="{{ false }}"><rect x="226" y="164.7" width="59.2" height="69.3" fill="url(#skyRain)"/></sc-if><sc-if value="{{wStorm}}" hint-placeholder-val="{{ false }}"><rect x="226" y="164.7" width="59.2" height="69.3" fill="url(#skyStorm)"/><rect class="flash" x="226" y="164.7" width="59.2" height="69.3" fill="#E9E6FF"/><path class="flash" d="M247.3 164.7 l-6 18.0 h7 l-9 20.8 l16 -24.9 h-7 l6 -13.9z" fill="#FFF6C8"/></sc-if><sc-if value="{{wNight}}" hint-placeholder-val="{{ false }}"><rect x="226" y="164.7" width="59.2" height="69.3" fill="url(#skyNight)"/><circle cx="268.6" cy="178.6" r="5.9" fill="#FFF4CC"/><circle cx="271.6" cy="176.8" r="5.3" fill="#26245E"/><g class="tw" fill="#FFFFFF"><circle cx="234.3" cy="173.0" r="1.4"/><circle cx="249.7" cy="185.5" r="1.1"/></g><g class="tw2" fill="#FFFFFF"><circle cx="243.8" cy="171.6" r="1"/><circle cx="258.6" cy="193.8" r="1.3"/></g></sc-if><sc-if value="{{wSun}}" hint-placeholder-val="{{ true }}"><g class="drift1"><g opacity="0.95" fill="#FFFFFF"><ellipse cx="216" cy="185.5" rx="10.4" ry="4.4"/><circle cx="211.6" cy="182.5" r="4.4"/><circle cx="219.0" cy="181.0" r="5.5"/></g></g><g class="drift2"><g opacity="0.85" fill="#FFFFFF"><ellipse cx="186" cy="175.1" rx="7.5" ry="3.2"/><circle cx="182.8" cy="172.9" r="3.2"/><circle cx="188.2" cy="171.9" r="4.0"/></g></g><g class="fly"><path d="M206 192.4q3-3 6 0q3-3 6 0" stroke="#4E4A70" stroke-width="1.4" fill="none" stroke-linecap="round"/></g></sc-if><sc-if value="{{wet}}" hint-placeholder-val="{{ false }}"><g class="drift3"><g opacity="0.95" fill="#8E96B0"><ellipse cx="206" cy="175.8" rx="11.8" ry="5.1"/><circle cx="200.9" cy="172.4" r="5.1"/><circle cx="209.4" cy="170.7" r="6.3"/></g></g><g class="drift4"><g opacity="0.9" fill="#A6ADC4"><ellipse cx="176" cy="185.5" rx="9.8" ry="4.2"/><circle cx="171.8" cy="182.7" r="4.2"/><circle cx="178.8" cy="181.3" r="5.2"/></g></g><g class="drift1"><g opacity="0.9" fill="#7D85A0"><ellipse cx="243.8" cy="170.2" rx="11.1" ry="4.7"/><circle cx="239.0" cy="167.1" r="4.7"/><circle cx="246.9" cy="165.5" r="5.9"/></g></g></sc-if><sc-if value="{{wNight}}" hint-placeholder-val="{{ false }}"><g class="drift2"><g opacity="0.8" fill="#4A4690"><ellipse cx="196" cy="189.0" rx="9.2" ry="3.9"/><circle cx="192.1" cy="186.3" r="3.9"/><circle cx="198.6" cy="185.0" r="4.9"/></g></g></sc-if><path d="M226 214.6C240.8 209.1 255.6 211.1 262.7 213.9S279.3 209.7 285.2 212.5V234.0H226Z" fill="{{hillFar}}"/><path d="M226 221.5C243.8 216.0 261.5 218.8 285.2 217.4V234.0H226Z" fill="{{hillNear}}"/><g class="{{swayClass}}"><path d="M238.7 216.7h3l-0.6 -10.0h-1.8z" fill="#7A5134"/><ellipse cx="240.2" cy="202.9" rx="5.9" ry="7.5" fill="{{treeCol}}"/><ellipse cx="237.8" cy="201.2" rx="3.0" ry="4.0" fill="#FFFFFF" opacity="0.12"/></g><sc-if value="{{wet}}" hint-placeholder-val="{{ false }}"><g class="rainfall"><path d="M212.0 124.7l-2.4 8 M215.5 144.7l-2.4 8 M212.0 164.7l-2.4 8 M215.5 184.7l-2.4 8 M212.0 204.7l-2.4 8 M215.5 224.7l-2.4 8 M219.0 124.7l-2.4 8 M222.5 144.7l-2.4 8 M219.0 164.7l-2.4 8 M222.5 184.7l-2.4 8 M219.0 204.7l-2.4 8 M222.5 224.7l-2.4 8 M226.0 124.7l-2.4 8 M229.5 144.7l-2.4 8 M226.0 164.7l-2.4 8 M229.5 184.7l-2.4 8 M226.0 204.7l-2.4 8 M229.5 224.7l-2.4 8 M233.0 124.7l-2.4 8 M236.5 144.7l-2.4 8 M233.0 164.7l-2.4 8 M236.5 184.7l-2.4 8 M233.0 204.7l-2.4 8 M236.5 224.7l-2.4 8 M240.0 124.7l-2.4 8 M243.5 144.7l-2.4 8 M240.0 164.7l-2.4 8 M243.5 184.7l-2.4 8 M240.0 204.7l-2.4 8 M243.5 224.7l-2.4 8 M247.0 124.7l-2.4 8 M250.5 144.7l-2.4 8 M247.0 164.7l-2.4 8 M250.5 184.7l-2.4 8 M247.0 204.7l-2.4 8 M250.5 224.7l-2.4 8 M254.0 124.7l-2.4 8 M257.5 144.7l-2.4 8 M254.0 164.7l-2.4 8 M257.5 184.7l-2.4 8 M254.0 204.7l-2.4 8 M257.5 224.7l-2.4 8 M261.0 124.7l-2.4 8 M264.5 144.7l-2.4 8 M261.0 164.7l-2.4 8 M264.5 184.7l-2.4 8 M261.0 204.7l-2.4 8 M264.5 224.7l-2.4 8 M268.0 124.7l-2.4 8 M271.5 144.7l-2.4 8 M268.0 164.7l-2.4 8 M271.5 184.7l-2.4 8 M268.0 204.7l-2.4 8 M271.5 224.7l-2.4 8 M275.0 124.7l-2.4 8 M278.5 144.7l-2.4 8 M275.0 164.7l-2.4 8 M278.5 184.7l-2.4 8 M275.0 204.7l-2.4 8 M278.5 224.7l-2.4 8 M282.0 124.7l-2.4 8 M285.5 144.7l-2.4 8 M282.0 164.7l-2.4 8 M285.5 184.7l-2.4 8 M282.0 204.7l-2.4 8 M285.5 224.7l-2.4 8 M289.0 124.7l-2.4 8 M292.5 144.7l-2.4 8 M289.0 164.7l-2.4 8 M292.5 184.7l-2.4 8 M289.0 204.7l-2.4 8 M292.5 224.7l-2.4 8 M296.0 124.7l-2.4 8 M299.5 144.7l-2.4 8 M296.0 164.7l-2.4 8 M299.5 184.7l-2.4 8 M296.0 204.7l-2.4 8 M299.5 224.7l-2.4 8" stroke="#DDE6FF" stroke-opacity="0.75" stroke-width="1.1" stroke-linecap="round"/></g><g fill="#EAF0FF" opacity="0.8"><ellipse class="slide1" cx="237.8" cy="178.6" rx="1.6" ry="2.2"/><ellipse class="slide2" cx="265.1" cy="173.0" rx="1.4" ry="2"/><ellipse class="slide3" cx="252.6" cy="199.3" rx="1.5" ry="2.1"/><circle cx="274.5" cy="206.3" r="1.2"/><circle cx="233.1" cy="213.2" r="1"/></g></sc-if></g><path d="M230.7 202.8L250.9 166.7h5.9L233.1 214.6z" fill="#FFFFFF" opacity="0.14"/><polygon points="290,156 285.2,164.7 285.2,234 290,234" fill="#E2D9F7"/><polygon points="226,156 290,156 285.2,164.7 226,164.7" fill="#D8CDF3"/><path d="M255.6 164.7V234M226 198.0H285.2" stroke="#FFFFFF" stroke-width="3.5"/><rect x="214" y="238" width="88" height="7" rx="2" fill="#FFFFFF" stroke="#E2D6FA"/><path d="M216 246h84" stroke="#3B2A6B" stroke-opacity="0.1" stroke-width="3"/><path d="M206 144H310" stroke="#A86A43" stroke-width="3.5" stroke-linecap="round"/><circle cx="205" cy="144" r="3.5" fill="#8A5634"/><circle cx="311" cy="144" r="3.5" fill="#8A5634"/><path d="M208 146H224C222 206 228 256 220 268C218 286 222 230 226 250H210C212 266 206 206 208 146Z" fill="url(#curtainB)"/><path d="M212.8 148C214.3 206 211.3 266 213.8 248" stroke="#5FA889" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><path d="M217.9 148C219.4 206 216.4 266 218.9 248" stroke="#5FA889" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><circle cx="210.4" cy="145" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="216.0" cy="145" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="221.6" cy="145" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><path d="M308 146H292C294 206 288 256 296 268C298 286 294 230 290 250H306C304 266 310 206 308 146Z" fill="url(#curtainB)"/><path d="M296.8 148C298.3 206 295.3 266 297.8 248" stroke="#5FA889" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><path d="M301.9 148C303.4 206 300.4 266 302.9 248" stroke="#5FA889" stroke-opacity="0.35" stroke-width="1.2" fill="none"/><circle cx="294.4" cy="145" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="300.0" cy="145" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/><circle cx="305.6" cy="145" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/>

      @@SHOP_F_SILL@@

      <!-- name plate -->
      <rect x="174" y="294" width="108" height="28" rx="10" fill="#FFFFFF" stroke="#E2D6FA" stroke-width="2"/>
      <path d="M178 324h100" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="4"/>
      <text x="228" y="313" text-anchor="middle" font-family="Fredoka, sans-serif" font-weight="600" font-size="{{plateFont}}" fill="#1F1B4D">{{name}}</text>

      <!-- nightstand -->
      <polygon points="283.0,520.0 307.0,520.0 323.8,548.5 295.1,548.5" fill="#3B2A6B" opacity="0.14"/><polygon points="294.4,488.2 321.6,488.2 321.6,544.7 294.4,544.7" fill="url(#woodV2)" stroke="#A86A43" stroke-width="1.2"/><path d="M296.4 515.3H319.6" stroke="#A86A43" stroke-width="1.2"/><circle cx="308.0" cy="504.3" r="1.8" fill="#8A5634"/><circle cx="308.0" cy="526.3" r="1.8" fill="#8A5634"/><polygon points="283.0,470.0 307.0,470.0 321.6,488.2 294.4,488.2" fill="url(#woodTop)" stroke="#A86A43" stroke-width="1.2"/><circle class="pulse" cx="301.5" cy="457.1" r="16" fill="url(#glow)"/><rect x="300.0" y="461.1" width="3" height="16" fill="#8A5634"/><ellipse cx="301.5" cy="478.1" rx="6" ry="2" fill="#8A5634"/><path d="M293.5 463.1L296.5 451.1H306.5L309.5 463.1Z" fill="#FFE7B0" stroke="#E8B860" stroke-width="1"/>
      <!-- bed: weekly dream -->
      <polygon points="165.0,520.0 273.0,520.0 327.8,645.4 141.9,645.4" fill="#3B2A6B" opacity="0.16"/><path d="M163 472V384Q219.0 332 275 384V472Z" fill="url(#woodV)" stroke="#8A5634" stroke-width="2"/><path d="M171 466V390Q219.0 346 267 390V466Z" fill="url(#tuft)" stroke="#C9865B" stroke-width="1.5"/><circle cx="185.0" cy="392" r="2.4" fill="#C9A6E8"/><circle cx="184.4" cy="391.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><circle cx="219.0" cy="380" r="2.4" fill="#C9A6E8"/><circle cx="218.4" cy="379.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><circle cx="253.0" cy="392" r="2.4" fill="#C9A6E8"/><circle cx="252.4" cy="391.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><circle cx="202.0" cy="414" r="2.4" fill="#C9A6E8"/><circle cx="201.4" cy="413.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><circle cx="236.0" cy="414" r="2.4" fill="#C9A6E8"/><circle cx="235.4" cy="413.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><circle cx="185.0" cy="436" r="2.4" fill="#C9A6E8"/><circle cx="184.4" cy="435.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><circle cx="219.0" cy="436" r="2.4" fill="#C9A6E8"/><circle cx="218.4" cy="435.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><circle cx="253.0" cy="436" r="2.4" fill="#C9A6E8"/><circle cx="252.4" cy="435.4" r="0.9" fill="#FFFFFF" opacity="0.7"/><rect x="151.1" y="598.9" width="10" height="38.9" rx="2" fill="#8A5634"/><rect x="306.6" y="598.9" width="10" height="38.9" rx="2" fill="#8A5634"/><polygon points="149.4,571.2 318.9,571.2 318.9,600.6 149.4,600.6" fill="url(#woodV)" stroke="#8A5634" stroke-width="1.5"/><polygon points="169.0,450.0 269.0,450.0 314.9,524.4 152.9,524.4" fill="#FBF9FF" stroke="#DCD2F2" stroke-width="1.5"/><polygon points="152.9,524.4 314.9,524.4 314.9,569.8 152.9,569.8" fill="#F2EEFB" stroke="#DCD2F2" stroke-width="1.5"/><ellipse cx="197.0" cy="472.2" rx="23.4" ry="4" fill="#3B2A6B" opacity="0.12"/><path d="M174.6 415.7Q195.0 407.7 215.4 415.7Q223.4 442.4 219.4 469.2Q195.0 475.2 170.6 469.2Q166.6 442.4 174.6 415.7Z" fill="url(#pillowG)" stroke="#CFC3EE" stroke-width="1.5" stroke-linejoin="round"/><path d="M178.6 420.5Q197.0 414.5 212.1 420.5Q220.2 442.4 215.4 464.4Q197.0 469.2 175.4 464.4Q173.8 442.4 178.6 420.5Z" fill="none" stroke="#E4DCF6" stroke-width="1.2" stroke-dasharray="2 2"/><path d="M177.6 418.7Q183.6 421.7 187.6 427.7" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M212.4 418.7Q206.4 421.7 202.4 427.7" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M173.6 466.2Q179.6 463.2 183.6 457.2" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M216.4 466.2Q210.4 463.2 206.4 457.2" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M176.6 466.2Q197.0 471.2 213.4 466.2" stroke="#CFC3EE" stroke-opacity="0.7" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M178.6 418.7Q195.0 411.7 209.4 417.7" stroke="#FFFFFF" stroke-width="2.5" fill="none" stroke-linecap="round" opacity="0.9"/><ellipse cx="249.3" cy="472.2" rx="23.4" ry="4" fill="#3B2A6B" opacity="0.12"/><path d="M223.6 415.7Q244.0 407.7 264.4 415.7Q275.7 442.4 275.0 469.2Q250.7 475.2 226.3 469.2Q218.9 442.4 223.6 415.7Z" fill="url(#pillowG)" stroke="#CFC3EE" stroke-width="1.5" stroke-linejoin="round"/><path d="M228.2 420.5Q249.3 414.5 261.7 420.5Q275.2 442.4 270.4 464.4Q249.3 469.2 230.4 464.4Q223.4 442.4 228.2 420.5Z" fill="none" stroke="#E4DCF6" stroke-width="1.2" stroke-dasharray="2 2"/><path d="M226.6 418.7Q232.6 421.7 236.6 427.7" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M261.4 418.7Q255.4 421.7 251.4 427.7" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M229.3 466.2Q235.3 463.2 239.3 457.2" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M272.0 466.2Q266.0 463.2 262.0 457.2" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/><path d="M232.3 466.2Q249.3 471.2 269.0 466.2" stroke="#CFC3EE" stroke-opacity="0.7" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M227.6 418.7Q244.0 411.7 258.4 417.7" stroke="#FFFFFF" stroke-width="2.5" fill="none" stroke-linecap="round" opacity="0.9"/><path d="M161.4 469.2L286.2 469.2L318.9 519.1L149.4 519.1Z" fill="url(#quiltTop)" stroke="#E07F57" stroke-width="1.5" stroke-linejoin="round"/><path d="M174.5 478.5L169.1 517.9" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="1.2" stroke-dasharray="4 3"/><path d="M225.7 478.5L233.9 517.9" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="1.2" stroke-dasharray="4 3"/><path d="M276.9 478.5L298.7 517.9" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="1.2" stroke-dasharray="4 3"/><path d="M162.1 490.1L294.1 490.1" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="1.2" stroke-dasharray="4 3"/><path d="M159.0 504.0L303.0 504.0" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="1.2" stroke-dasharray="4 3"/><path d="M163.3 497.0Q178.4 506.3 185.4 515.6" stroke="#D9714A" stroke-opacity="0.22" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M171.1 484.3Q192.2 498.8 201.3 513.3" stroke="#D9714A" stroke-opacity="0.22" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M295.8 497.0Q284.6 506.3 281.4 515.6" stroke="#D9714A" stroke-opacity="0.22" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M282.8 484.3Q267.6 498.8 264.5 513.3" stroke="#D9714A" stroke-opacity="0.22" stroke-width="3" fill="none" stroke-linecap="round"/><path d="M154.5 514.4L311.8 514.4" stroke="#FFFFFF" stroke-opacity="0.35" stroke-width="2.5" stroke-linecap="round"/><polygon points="161.4,469.2 286.2,469.2 290.8,476.2 159.7,476.2" fill="#FFFFFF" stroke="#E4DCF6" stroke-width="1.2"/><path d="M159.7 477.7L290.8 477.7" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="2"/><path d="M149.4 519.1L318.9 519.1L319.9 592.4Q305.6 595.4 291.3 592.4Q277.0 597.4 262.7 592.4Q248.4 595.4 234.1 592.4Q219.9 597.4 205.6 592.4Q191.3 595.4 177.0 592.4Q162.7 597.4 148.4 592.4Z" fill="url(#quiltFront)" stroke="#E07F57" stroke-width="1.5" stroke-linejoin="round"/><path d="M177.0 523.1C179.0 543.1 175.0 576.4 177.0 594.4" stroke="#C9603A" stroke-opacity="0.2" stroke-width="5" fill="none" stroke-linecap="round"/><path d="M180.0 525.1C182.0 543.1 178.0 576.4 180.0 592.4" stroke="#FFFFFF" stroke-opacity="0.3" stroke-width="1.5" fill="none"/><path d="M205.6 523.1C207.6 543.1 203.6 576.4 205.6 594.4" stroke="#C9603A" stroke-opacity="0.2" stroke-width="5" fill="none" stroke-linecap="round"/><path d="M208.6 525.1C210.6 543.1 206.6 576.4 208.6 592.4" stroke="#FFFFFF" stroke-opacity="0.3" stroke-width="1.5" fill="none"/><path d="M234.1 523.1C236.1 543.1 232.1 576.4 234.1 594.4" stroke="#C9603A" stroke-opacity="0.2" stroke-width="5" fill="none" stroke-linecap="round"/><path d="M237.1 525.1C239.1 543.1 235.1 576.4 237.1 592.4" stroke="#FFFFFF" stroke-opacity="0.3" stroke-width="1.5" fill="none"/><path d="M262.7 523.1C264.7 543.1 260.7 576.4 262.7 594.4" stroke="#C9603A" stroke-opacity="0.2" stroke-width="5" fill="none" stroke-linecap="round"/><path d="M265.7 525.1C267.7 543.1 263.7 576.4 265.7 592.4" stroke="#FFFFFF" stroke-opacity="0.3" stroke-width="1.5" fill="none"/><path d="M291.3 523.1C293.3 543.1 289.3 576.4 291.3 594.4" stroke="#C9603A" stroke-opacity="0.2" stroke-width="5" fill="none" stroke-linecap="round"/><path d="M294.3 525.1C296.3 543.1 292.3 576.4 294.3 592.4" stroke="#FFFFFF" stroke-opacity="0.3" stroke-width="1.5" fill="none"/><path d="M149.4 520.1L318.9 520.1" stroke="#FFC2A4" stroke-width="2"/>
      <g transform="translate(-6 -8)"><path d="M288 350c0-8 10-10 13-4 3-7 15-5 14 3 7 0 8 10 0 10h-25c-7 0-8-9-2-9z" fill="#FFFFFF" stroke="#DED4FF" stroke-width="1.5"/><path d="M295 351h7l-7 6h7M308 349h5l-5 5h5" stroke="#8E7CF0" stroke-width="1.6" fill="none" stroke-linecap="round" stroke-linejoin="round"/></g>

      @@SHOP_F_MID@@

      @@SHOP_F_BED@@

      <!-- wardrobe on the right wall -->
      @@WARDROBE@@
      <path class="tw" d="M340 214l1.6 3.6 3.6 1.6-3.6 1.6-1.6 3.6-1.6-3.6-3.6-1.6 3.6-1.6z" fill="#FFD66B"/>

      <!-- rug, egg, toolbox -->
      <g transform="translate(0 -36)"><ellipse cx="214" cy="716" rx="112" ry="30" fill="#A9B68A" stroke="#8D9B6C" stroke-width="2"/><ellipse cx="214" cy="716" rx="101" ry="26" fill="url(#rugB)"/>
      <ellipse cx="214" cy="716" rx="80" ry="19" fill="none" stroke="#B9C59B" stroke-width="6"/><ellipse cx="214" cy="716" rx="50" ry="12" fill="none" stroke="#D3DABD" stroke-width="4"/></g>
      <g transform="translate(-262 10)">
      <ellipse cx="350" cy="702" rx="28" ry="6" fill="#3B2A6B" opacity="0.15"/>
      <ellipse cx="350" cy="672" rx="15" ry="19" fill="#FFF6D6" stroke="#E9B949" stroke-width="1.5"/>
      <path d="M344 662c-3 2-4 6-3 9" stroke="#FFFFFF" stroke-width="2.5" stroke-linecap="round" fill="none"/>
      <path d="M338 670l5 4 4-5 5 5 6-4" stroke="#D99A1F" stroke-width="1.6" fill="none" stroke-linejoin="round"/>
      <path d="M330 680c4 12 36 12 40 0v9c-4 7-36 7-40 0z" fill="#B9804A" stroke="#8A5634"/>
      <path d="M334 686l6 4M346 688l5 3M358 686l6 3" stroke="#8A5634" stroke-width="1.2"/>
      </g>
      <ellipse cx="320" cy="736" rx="32" ry="5" fill="#3B2A6B" opacity="0.15"/>
      <rect x="292" y="708" width="58" height="26" rx="5" fill="#8A9A6B" stroke="#5E6B47" stroke-width="1.5"/>
      <path d="M292 718h58" stroke="#5E6B47" stroke-width="1.5"/>
      <path d="M311 708v-7h20v7" stroke="#4E5A3B" stroke-width="3" fill="none"/>
      <rect x="316" y="715" width="10" height="6" rx="1.5" fill="#FFD66B" stroke="#B88A1C"/>

      @@SHOP_F_FRONT@@

      <!-- stairs down: the doorway in the left wall (tap to go downstairs) -->
      @@STAIRS_DOWN@@

      <sc-if value="{{wSun}}" hint-placeholder-val="{{ true }}"><g style="mix-blend-mode:screen" opacity="0.9"><polygon points="222,160 256,160 190,600 90,600" fill="url(#beam)"/><polygon points="262,160 292,160 270,600 200,600" fill="url(#beam)" opacity="0.75"/></g></sc-if>
      <rect width="390" height="844" fill="url(#warmth)" style="pointer-events:none"/>
<sc-if value="{{wRain}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#4E5E80" opacity="0.14"/></sc-if><sc-if value="{{wStorm}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#262C4E" opacity="0.24"/></sc-if><sc-if value="{{night}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#1A1545" opacity="0.3"/></sc-if>
      @@SHOP_F_GLOW@@
    </svg>

    <div onPointerDown="{{look.down}}" onPointerMove="{{look.move}}" onPointerUp="{{look.up}}" onPointerCancel="{{look.up}}" style="position:absolute;inset:0;touch-action:none"></div>
    <button type="button" class="hot" onClick="{{goDown}}" aria-label="Stairs: go downstairs" data-clip="poly:0,228 48,246 48,614 0,626" style="left:0;top:236px;width:56px;height:420px"></button>
    <button type="button" class="hot" onClick="{{unlockLocker}}" aria-label="App locker: guarded apps" data-clip="poly:76,238 150,238 150,534 76,534" style="left:84px;top:242px;width:66px;height:272px"></button>
    <button type="button" class="hot" onClick="{{open.bed}}" aria-label="Bed: weekly dream" data-clip="poly:158,402 180,378 221,364 262,378 284,402 284,488 332,488 332,632 324,670 148,670 142,632 142,500 158,488" style="left:154px;top:332px;width:166px;height:270px"></button>
    <button type="button" class="hot" onClick="{{open.wardrobe}}" aria-label="Wardrobe: dress up" data-clip="poly:334,190 390,146 390,692 334,672" style="left:326px;top:146px;width:62px;height:500px"></button>
    <button type="button" class="hot" onClick="{{blobTap}}" onPointerDown="{{rub.down}}" onPointerMove="{{rub.move}}" onPointerUp="{{rub.up}}" onPointerCancel="{{rub.up}}" aria-label="{{blobLabel}}" data-clip="ellipse:217,681,56,53" style="left:160px;top:627px;width:114px;height:108px;touch-action:none"></button>
  </div>
  </sc-if>

  <!-- Mochi: follows you between floors -->
  <svg width="390" height="844" viewBox="0 0 390 844" aria-hidden="true" style="position:absolute;left:0;top:0;pointer-events:none">
    <sc-if value="{{atDesk}}" hint-placeholder-val="{{ false }}">
      <svg x="166.3" y="434.4" width="96" height="96" viewBox="0 0 200 200">
        <circle cx="24" cy="124" r="18" fill="url(#body)"/><circle cx="24" cy="124" r="18" fill="url(#bodyShade)"/><circle cx="24" cy="124" r="18" fill="none" stroke="#2A1C6B" stroke-opacity="0.14" stroke-width="2.5"/><circle cx="176" cy="124" r="18" fill="url(#body)"/><circle cx="176" cy="124" r="18" fill="url(#bodyShade)"/><circle cx="176" cy="124" r="18" fill="none" stroke="#2A1C6B" stroke-opacity="0.14" stroke-width="2.5"/><path d="M100 42C158 42 183 92 182 136C181 168 166 178 100 178C34 178 19 168 18 136C17 92 42 42 100 42Z" fill="url(#body)"/><g clip-path="url(#mochiClip)"><path d="M100 42C158 42 183 92 182 136C181 168 166 178 100 178C34 178 19 168 18 136C17 92 42 42 100 42Z" fill="url(#bodyShade)"/><path d="M100 42C158 42 183 92 182 136C181 168 166 178 100 178C34 178 19 168 18 136C17 92 42 42 100 42Z" fill="none" stroke="url(#bodyRim)" stroke-width="7"/></g><path d="M100 42C158 42 183 92 182 136C181 168 166 178 100 178C34 178 19 168 18 136C17 92 42 42 100 42Z" fill="none" stroke="#2A1C6B" stroke-opacity="0.14" stroke-width="2.5"/><ellipse cx="132" cy="76" rx="34" ry="20" transform="rotate(35 132 76)" fill="url(#bodyGloss)" opacity="0.55"/><path d="M150 92Q144 64 118 54" stroke="#FFFFFF" stroke-opacity="0.85" stroke-width="7" fill="none" stroke-linecap="round"/><circle cx="105" cy="50" r="3.5" fill="#FFFFFF" opacity="0.8"/>
        <sc-if value="{{hatBeret}}" hint-placeholder-val="{{ true }}"><ellipse cx="100" cy="34" rx="46" ry="13" fill="#5B4BD6" transform="rotate(10 100 34)"/><circle cx="100" cy="20" r="7" fill="#5B4BD6"/></sc-if>
        <sc-if value="{{hatFlowers}}" hint-placeholder-val="{{ false }}"><path d="M50 58Q100 14 150 58" stroke="#4FA872" stroke-width="3.4" fill="none" stroke-linecap="round"/><ellipse cx="48.9" cy="60.9" rx="7.2" ry="3.3" transform="rotate(-40.2 48.9 60.9)" fill="#7FD3A6" stroke="#4FA872" stroke-width="1.2"/><ellipse cx="67.7" cy="35.6" rx="7.2" ry="3.3" transform="rotate(63.4 67.7 35.6)" fill="#7FD3A6" stroke="#4FA872" stroke-width="1.2"/><ellipse cx="89.0" cy="27.9" rx="7.2" ry="3.3" transform="rotate(80.5 89.0 27.9)" fill="#7FD3A6" stroke="#4FA872" stroke-width="1.2"/><ellipse cx="111.0" cy="27.9" rx="7.2" ry="3.3" transform="rotate(99.5 111.0 27.9)" fill="#7FD3A6" stroke="#4FA872" stroke-width="1.2"/><ellipse cx="132.3" cy="35.6" rx="7.2" ry="3.3" transform="rotate(116.6 132.3 35.6)" fill="#7FD3A6" stroke="#4FA872" stroke-width="1.2"/><ellipse cx="151.1" cy="60.9" rx="7.2" ry="3.3" transform="rotate(40.2 151.1 60.9)" fill="#7FD3A6" stroke="#4FA872" stroke-width="1.2"/><circle cx="62.8" cy="40.9" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="67.3" cy="45.3" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="64.5" cy="51.0" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="58.2" cy="50.1" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="57.1" cy="43.8" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="62.0" cy="46.2" r="3.1" fill="#F08A3C"/><circle cx="61.1" cy="45.2" r="1.0" fill="#FFFFFF" opacity="0.7"/><circle cx="80.0" cy="30.8" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="86.3" cy="33.9" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="85.3" cy="40.8" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="78.4" cy="42.1" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="75.1" cy="35.8" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="81.0" cy="36.7" r="3.5" fill="#FFC93D"/><circle cx="80.0" cy="35.6" r="1.1" fill="#FFFFFF" opacity="0.7"/><circle cx="100.0" cy="25.9" r="7.0" fill="#FF8FB1" stroke="#E8668F" stroke-width="1.3"/><circle cx="107.2" cy="31.2" r="7.0" fill="#FF8FB1" stroke="#E8668F" stroke-width="1.3"/><circle cx="104.5" cy="39.6" r="7.0" fill="#FF8FB1" stroke="#E8668F" stroke-width="1.3"/><circle cx="95.5" cy="39.6" r="7.0" fill="#FF8FB1" stroke="#E8668F" stroke-width="1.3"/><circle cx="92.8" cy="31.2" r="7.0" fill="#FF8FB1" stroke="#E8668F" stroke-width="1.3"/><circle cx="100.0" cy="33.5" r="4.3" fill="#FFD66B"/><circle cx="98.7" cy="32.1" r="1.4" fill="#FFFFFF" opacity="0.7"/><circle cx="120.5" cy="30.9" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="125.0" cy="36.3" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="121.2" cy="42.2" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="114.4" cy="40.5" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="113.9" cy="33.5" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="119.0" cy="36.7" r="3.5" fill="#FFC93D"/><circle cx="118.0" cy="35.6" r="1.1" fill="#FFFFFF" opacity="0.7"/><circle cx="137.4" cy="40.8" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="142.9" cy="44.0" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="141.6" cy="50.2" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="135.3" cy="50.9" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="132.7" cy="45.1" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="138.0" cy="46.2" r="3.1" fill="#F08A3C"/><circle cx="137.1" cy="45.2" r="1.0" fill="#FFFFFF" opacity="0.7"/><!--/flowers--></sc-if>
        <sc-if value="{{glasses}}" hint-placeholder-val="{{ false }}"><path d="M40 98H60M140 98H160" stroke="#1F1B4D" stroke-width="5" stroke-linecap="round"/></sc-if>
      </svg>
      <rect x="193.3" y="468.6" width="6" height="100.8" rx="2.5" fill="#6F7E55"/><rect x="194.3" y="470.6" width="1.6" height="96.8" rx="0.8" fill="#9DAC7E"/><rect x="231.1" y="468.6" width="6" height="100.8" rx="2.5" fill="#6F7E55"/><rect x="232.1" y="470.6" width="1.6" height="96.8" rx="0.8" fill="#9DAC7E"/><rect x="193.7" y="468.6" width="42.9" height="15.1" rx="5" fill="#8A9A6B" stroke="#6F7E55" stroke-width="1.5"/><path d="M198.7 472.1H231.6" stroke="#B3C097" stroke-width="1.6" stroke-linecap="round"/><rect x="205.1" y="483.7" width="5" height="42.9" rx="2" fill="#76855B"/><rect x="220.2" y="483.7" width="5" height="42.9" rx="2" fill="#76855B"/>
    </sc-if>
    <sc-if value="{{onFloor}}" hint-placeholder-val="{{ true }}">
      <g id="mochiShadow"><ellipse cx="{{blob.cx}}" cy="{{blob.sy}}" rx="56" ry="7" fill="#1F1B4D" opacity="0.18"/></g>
      <g id="mochiRun">
      <g class="{{blobAnim}}"><g id="jelly">
        <svg x="{{blob.x}}" y="{{blob.y}}" width="130" height="130" viewBox="0 0 200 200">
          <circle cx="26" cy="156" r="18" fill="url(#body)"/><circle cx="26" cy="156" r="18" fill="url(#bodyShade)"/><circle cx="26" cy="156" r="18" fill="none" stroke="#2A1C6B" stroke-opacity="0.14" stroke-width="2.5"/><circle cx="174" cy="156" r="18" fill="url(#body)"/><circle cx="174" cy="156" r="18" fill="url(#bodyShade)"/><circle cx="174" cy="156" r="18" fill="none" stroke="#2A1C6B" stroke-opacity="0.14" stroke-width="2.5"/><path d="M100 42C158 42 183 92 182 136C181 168 166 178 100 178C34 178 19 168 18 136C17 92 42 42 100 42Z" fill="url(#body)"/><g clip-path="url(#mochiClip)"><path d="M100 42C158 42 183 92 182 136C181 168 166 178 100 178C34 178 19 168 18 136C17 92 42 42 100 42Z" fill="url(#bodyShade)"/><path d="M100 42C158 42 183 92 182 136C181 168 166 178 100 178C34 178 19 168 18 136C17 92 42 42 100 42Z" fill="none" stroke="url(#bodyRim)" stroke-width="7"/></g><path d="M100 42C158 42 183 92 182 136C181 168 166 178 100 178C34 178 19 168 18 136C17 92 42 42 100 42Z" fill="none" stroke="#2A1C6B" stroke-opacity="0.14" stroke-width="2.5"/><ellipse cx="68" cy="76" rx="34" ry="20" transform="rotate(-35 68 76)" fill="url(#bodyGloss)" opacity="0.55"/><path d="M50 92Q56 64 82 54" stroke="#FFFFFF" stroke-opacity="0.85" stroke-width="7" fill="none" stroke-linecap="round"/><circle cx="95" cy="50" r="3.5" fill="#FFFFFF" opacity="0.8"/>
          <sc-if value="{{hatBeret}}" hint-placeholder-val="{{ true }}"><ellipse cx="100" cy="34" rx="46" ry="13" fill="#5B4BD6" transform="rotate(-10 100 34)"/><circle cx="100" cy="20" r="7" fill="#5B4BD6"/></sc-if>
          <sc-if value="{{hatFlowers}}" hint-placeholder-val="{{ false }}"><path d="M50 58Q100 14 150 58" stroke="#4FA872" stroke-width="3.4" fill="none" stroke-linecap="round"/><ellipse cx="48.9" cy="60.9" rx="7.2" ry="3.3" transform="rotate(-40.2 48.9 60.9)" fill="#7FD3A6" stroke="#4FA872" stroke-width="1.2"/><ellipse cx="67.7" cy="35.6" rx="7.2" ry="3.3" transform="rotate(63.4 67.7 35.6)" fill="#7FD3A6" stroke="#4FA872" stroke-width="1.2"/><ellipse cx="89.0" cy="27.9" rx="7.2" ry="3.3" transform="rotate(80.5 89.0 27.9)" fill="#7FD3A6" stroke="#4FA872" stroke-width="1.2"/><ellipse cx="111.0" cy="27.9" rx="7.2" ry="3.3" transform="rotate(99.5 111.0 27.9)" fill="#7FD3A6" stroke="#4FA872" stroke-width="1.2"/><ellipse cx="132.3" cy="35.6" rx="7.2" ry="3.3" transform="rotate(116.6 132.3 35.6)" fill="#7FD3A6" stroke="#4FA872" stroke-width="1.2"/><ellipse cx="151.1" cy="60.9" rx="7.2" ry="3.3" transform="rotate(40.2 151.1 60.9)" fill="#7FD3A6" stroke="#4FA872" stroke-width="1.2"/><circle cx="62.8" cy="40.9" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="67.3" cy="45.3" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="64.5" cy="51.0" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="58.2" cy="50.1" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="57.1" cy="43.8" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="62.0" cy="46.2" r="3.1" fill="#F08A3C"/><circle cx="61.1" cy="45.2" r="1.0" fill="#FFFFFF" opacity="0.7"/><circle cx="80.0" cy="30.8" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="86.3" cy="33.9" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="85.3" cy="40.8" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="78.4" cy="42.1" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="75.1" cy="35.8" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="81.0" cy="36.7" r="3.5" fill="#FFC93D"/><circle cx="80.0" cy="35.6" r="1.1" fill="#FFFFFF" opacity="0.7"/><circle cx="100.0" cy="25.9" r="7.0" fill="#FF8FB1" stroke="#E8668F" stroke-width="1.3"/><circle cx="107.2" cy="31.2" r="7.0" fill="#FF8FB1" stroke="#E8668F" stroke-width="1.3"/><circle cx="104.5" cy="39.6" r="7.0" fill="#FF8FB1" stroke="#E8668F" stroke-width="1.3"/><circle cx="95.5" cy="39.6" r="7.0" fill="#FF8FB1" stroke="#E8668F" stroke-width="1.3"/><circle cx="92.8" cy="31.2" r="7.0" fill="#FF8FB1" stroke="#E8668F" stroke-width="1.3"/><circle cx="100.0" cy="33.5" r="4.3" fill="#FFD66B"/><circle cx="98.7" cy="32.1" r="1.4" fill="#FFFFFF" opacity="0.7"/><circle cx="120.5" cy="30.9" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="125.0" cy="36.3" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="121.2" cy="42.2" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="114.4" cy="40.5" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="113.9" cy="33.5" r="5.6" fill="#FFFFFF" stroke="#F2B8CC" stroke-width="1.3"/><circle cx="119.0" cy="36.7" r="3.5" fill="#FFC93D"/><circle cx="118.0" cy="35.6" r="1.1" fill="#FFFFFF" opacity="0.7"/><circle cx="137.4" cy="40.8" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="142.9" cy="44.0" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="141.6" cy="50.2" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="135.3" cy="50.9" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="132.7" cy="45.1" r="5.0" fill="#FFD66B" stroke="#E8A93A" stroke-width="1.3"/><circle cx="138.0" cy="46.2" r="3.1" fill="#F08A3C"/><circle cx="137.1" cy="45.2" r="1.0" fill="#FFFFFF" opacity="0.7"/><!--/flowers--></sc-if>
          <sc-if value="{{faceHappy}}" hint-placeholder-val="{{ true }}"><path d="M68 112Q80 96 92 112M108 112Q120 96 132 112" stroke="#1F1B4D" stroke-width="7" fill="none" stroke-linecap="round"/><path d="M92 128Q96 134 100 129Q104 134 108 128" stroke="#1F1B4D" stroke-width="5" fill="none" stroke-linecap="round" stroke-linejoin="round"/></sc-if>
          <sc-if value="{{faceLook}}" hint-placeholder-val="{{ false }}"><ellipse cx="{{eye.lx}}" cy="{{eye.ly}}" rx="10.5" ry="15.5" fill="#1F1B4D"/><ellipse cx="{{eye.rx}}" cy="{{eye.ry}}" rx="10.5" ry="15.5" fill="#1F1B4D"/><circle cx="{{eye.lhx}}" cy="{{eye.lhy}}" r="3.6" fill="#FFFFFF"/><circle cx="{{eye.rhx}}" cy="{{eye.rhy}}" r="3.6" fill="#FFFFFF"/><path d="M92 129Q100 136 108 129" stroke="#1F1B4D" stroke-width="4.5" fill="none" stroke-linecap="round"/></sc-if>
          <sc-if value="{{faceRub}}" hint-placeholder-val="{{ false }}"><path d="M70 98L88 107L70 116M130 98L112 107L130 116" stroke="#1F1B4D" stroke-width="7" fill="none" stroke-linecap="round" stroke-linejoin="round"/></sc-if>
          <sc-if value="{{glasses}}" hint-placeholder-val="{{ false }}"><circle cx="78" cy="110" r="20" fill="none" stroke="#1F1B4D" stroke-width="5"/><circle cx="122" cy="110" r="20" fill="none" stroke="#1F1B4D" stroke-width="5"/><path d="M98 110h4" stroke="#1F1B4D" stroke-width="5"/></sc-if>
          <sc-if value="{{faceCalm}}" hint-placeholder-val="{{ true }}"><ellipse cx="62" cy="126" rx="12" ry="6.5" fill="#FF7E9D" opacity="0.22"/><ellipse cx="138" cy="126" rx="12" ry="6.5" fill="#FF7E9D" opacity="0.22"/></sc-if>
          <sc-if value="{{faceRub}}" hint-placeholder-val="{{ false }}"><path d="M89 124H111Q110 143 100 143Q90 143 89 124Z" fill="#1F1B4D"/><path d="M93 137Q100 132 107 137Q104 142 100 142Q96 142 93 137Z" fill="#FF7A9C"/><ellipse cx="60" cy="128" rx="15" ry="8" fill="#FF6F91" opacity="0.6"/><ellipse cx="140" cy="128" rx="15" ry="8" fill="#FF6F91" opacity="0.6"/></sc-if>
        </svg>
      </g></g>
      <sc-if value="{{rubbed}}" hint-placeholder-val="{{ false }}">
        <sc-for list="{{sparkles}}" as="sp" hint-placeholder-count="7"><svg x="{{sp.x}}" y="{{sp.y}}" width="{{sp.s}}" height="{{sp.s}}" viewBox="0 0 20 20" overflow="visible"><path class="{{sp.cls}}" d="M10 0l2.6 7.4L20 10l-7.4 2.6L10 20l-2.6-7.4L0 10l7.4-2.6z" fill="{{sp.c}}"/></svg></sc-for>
        <sc-for list="{{hearts}}" as="h" hint-placeholder-count="3"><svg x="{{h.x}}" y="{{h.y}}" width="18" height="18" viewBox="0 0 24 24" overflow="visible"><path class="{{h.cls}}" d="M12 7c-3-6-12-3-8 4l8 8 8-8c4-7-5-10-8-4z" fill="#F06FA8"/></svg></sc-for>
      </sc-if>
      <sc-if value="{{petted}}" hint-placeholder-val="{{ false }}"><svg x="{{blob.hx}}" y="{{blob.hy}}" width="26" height="26" viewBox="0 0 24 24"><path d="M12 7c-3-6-12-3-8 4l8 8 8-8c4-7-5-10-8-4z" fill="#F06FA8"/></svg></sc-if>
      </g>
    </sc-if>
    <clipPath id="mochiStairClip"><polygon points="47.8,-200 420,-200 420,900 -20,900 -20,662.5 47.8,573.2"/><polygon points="47.8,253.2 6.4,231.6 6.4,641.6 47.8,573.2"/></clipPath>
  </svg>

  <!-- the stair railing, in its own layer above Mochi so he climbs behind it. It slides with the
       ground floor and never changes, so tapping the stairs leaves them exactly as they are. -->
  <sc-if value="{{ground}}" hint-placeholder-val="{{ @@GROUND_DEFAULT@@ }}">
  <div class="{{groundAnim}}" style="position:absolute;left:0;top:0;width:390px;height:844px;pointer-events:none">
    <svg width="390" height="844" viewBox="0 0 390 844" aria-hidden="true" class="{{shake}}" style="position:absolute;left:0;top:0">
      <mask id="railMask" maskUnits="userSpaceOnUse" x="0" y="0" width="390" height="844">@@STAIR_RAIL_MASK@@</mask>
      @@STAIR_RAIL@@
      <g mask="url(#railMask)">
        <sc-if value="{{wRain}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#4E5E80" opacity="0.14"/></sc-if><sc-if value="{{wStorm}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#262C4E" opacity="0.24"/></sc-if><sc-if value="{{night}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#1A1545" opacity="0.36"/><circle cx="156" cy="470" r="32" fill="url(#glow)"/><ellipse cx="222" cy="448" rx="54" ry="34" fill="url(#glow)"/></sc-if>
      </g>
    </svg>
  </div>
  </sc-if>
  <sc-if value="{{wStorm}}" hint-placeholder-val="{{ false }}"><div class="roomFlash" style="position:absolute;inset:0;background:#EEF0FF;pointer-events:none"></div></sc-if>

  <!-- top bar: level with glimmering XP, and coins -->
  <div style="position:absolute;left:16px;right:16px;top:44px;display:flex;justify-content:flex-start;align-items:center;gap:10px">
    <div id="hudLevel" role="img" aria-label="Level 3, 86 XP to level 4" style="height:48px;display:flex;align-items:center;gap:10px;padding:0 14px 0 6px;border:0;border-radius:24px;background:rgba(255,248,238,0.94);box-shadow:0 6px 18px rgba(74,51,36,0.18);font-family:'Nunito',sans-serif">
      <span style="width:36px;height:36px;border-radius:18px;background:#2F2A3E;color:#FFF8EE;display:flex;align-items:center;justify-content:center;font-family:'Fredoka',sans-serif;font-weight:700;font-size:17px;position:relative">3<svg class="tw" aria-hidden="true" width="12" height="12" viewBox="0 0 12 12" style="position:absolute;right:-3px;top:-3px"><path d="M6 0l1.6 4.4L12 6l-4.4 1.6L6 12 4.4 7.6 0 6l4.4-1.6z" fill="#FFD23F"/></svg></span>
      <span style="display:flex;flex-direction:column;align-items:flex-start;gap:4px">
        <span style="font-size:13px;font-weight:800;color:#3A2F28">86 XP to level 4</span>
        <span style="width:104px;height:9px;border-radius:5px;background:#E9DCC9;overflow:hidden;position:relative;display:block">
          <span style="position:absolute;left:0;top:0;bottom:0;width:45px;border-radius:5px;background:linear-gradient(90deg,#E9A94B,#F5C451 70%,#FFE08A);overflow:hidden;display:block"><span class="glint"></span></span>
        </span>
      </span>
    </div>
    <div id="hudCoins" role="img" aria-label="{{coinLabel}}" style="margin-left:auto;height:48px;display:flex;align-items:center;gap:8px;padding:0 16px 0 8px;border:0;border-radius:24px;background:rgba(255,248,238,0.94);box-shadow:0 6px 18px rgba(74,51,36,0.18)">
      <span style="width:32px;height:32px;border-radius:16px;background:radial-gradient(circle at 35% 30%,#FFF1B8,#FFC43D 55%,#E59A12);box-shadow:inset 0 0 0 2px #E59A12;position:relative;overflow:hidden;display:flex;align-items:center;justify-content:center;font-family:'Fredoka',sans-serif;font-weight:700;font-size:15px;color:#8A5A0A">B<span class="glint"></span></span>
      <span style="font-family:'Fredoka',sans-serif;font-weight:700;font-size:19px;color:#3A2F28">{{coins}}</span>
    </div>
    <button type="button" class="gear" onClick="{{open.settings}}" aria-label="Settings" style="flex:none;width:48px;height:48px;margin-left:-2px;padding:0;border:0;border-radius:24px;background:rgba(255,248,238,0.94);box-shadow:0 6px 18px rgba(74,51,36,0.18);display:flex;align-items:center;justify-content:center;-webkit-tap-highlight-color:transparent;outline:none"><svg aria-hidden="true" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#3A3346" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19.26,9.75 L22.02,10.07 L22.02,13.93 L19.26,14.25 L18.72,15.55 L20.44,17.72 L17.72,20.44 L15.55,18.72 L14.25,19.26 L13.93,22.02 L10.07,22.02 L9.75,19.26 L8.45,18.72 L6.28,20.44 L3.56,17.72 L5.28,15.55 L4.74,14.25 L1.98,13.93 L1.98,10.07 L4.74,9.75 L5.28,8.45 L3.56,6.28 L6.28,3.56 L8.45,5.28 L9.75,4.74 L10.07,1.98 L13.93,1.98 L14.25,4.74 L15.55,5.28 L17.72,3.56 L20.44,6.28 L18.72,8.45Z" stroke-width="1.9"/><circle cx="12" cy="12" r="3.1"/></svg></button>
  </div>

@@SHEET@@
</div>
</x-dc>
@@SCRIPT@@
</body>
</html>
