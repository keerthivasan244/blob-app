  <!-- the card that slides up when something is tapped -->
  <sc-if value="{{hasSheet}}" hint-placeholder-val="{{ @@SHEET_HINT@@ }}">
    <button type="button" aria-label="Close" onClick="{{close}}" style="position:absolute;inset:0;border:0;padding:0;background:rgba(31,27,77,0.36);cursor:pointer"></button>
    <section aria-label="{{s.title}}" style="position:absolute;left:0;right:0;bottom:0;background:#FFFFFF;border-radius:28px 28px 0 0;padding:10px 20px 26px;box-shadow:0 -12px 30px rgba(31,27,77,0.2)">
      <div style="width:44px;height:5px;border-radius:3px;background:#DED4FF;margin:0 auto 8px"></div>
      <div style="display:flex;align-items:center;justify-content:space-between;gap:12px">
        <h2 style="margin:0;font-family:'Fredoka',sans-serif;font-weight:600;font-size:18px;color:#5E5A80">{{s.title}}</h2>
        <button type="button" onClick="{{close}}" aria-label="Close" style="width:44px;height:44px;border:0;border-radius:14px;background:#F7F4FF;display:flex;align-items:center;justify-content:center;cursor:pointer">
          <svg aria-hidden="true" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#5B4BD6" stroke-width="2.8" stroke-linecap="round"><path d="M6 6l12 12M18 6L6 18"/></svg>
        </button>
      </div>
      <p style="margin:2px 0 0;font-family:'Fredoka',sans-serif;font-weight:700;font-size:32px;line-height:1.1;color:#1F1B4D">{{s.big}}</p>
      <p style="margin:4px 0 0;font-size:15px;font-weight:700;color:#5E5A80">{{s.sub}}</p>

      <!-- shop: decorate the house and dress Mochi -->
      <sc-if value="{{s.isShop}}" hint-placeholder-val="{{ false }}">
        <div role="group" aria-label="Shop section" style="display:flex;gap:6px;margin-top:12px;padding:4px;border-radius:18px;background:#F7F4FF">
          <sc-for list="{{shopTabs}}" as="tb" hint-placeholder-count="2">
            <sc-if value="{{tb.on}}" hint-placeholder-val="{{ false }}"><button type="button" aria-pressed="true" onClick="{{tb.go}}" style="flex:1;height:44px;border:0;border-radius:14px;background:#5B4BD6;color:#FFFFFF;font-family:'Nunito',sans-serif;font-size:15px;font-weight:800;cursor:pointer">{{tb.label}}</button></sc-if>
            <sc-if value="{{tb.off}}" hint-placeholder-val="{{ true }}"><button type="button" aria-pressed="false" onClick="{{tb.go}}" style="flex:1;height:44px;border:0;border-radius:14px;background:transparent;color:#5E5A80;font-family:'Nunito',sans-serif;font-size:15px;font-weight:800;cursor:pointer">{{tb.label}}</button></sc-if>
          </sc-for>
        </div>
        <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:8px;margin-top:10px">
          <sc-for list="{{shopItems}}" as="it" hint-placeholder-count="6">
            <button type="button" onClick="{{it.tap}}" aria-label="{{it.aria}}" style="height:112px;border:2px solid #EEEAFE;border-radius:18px;background:#FFFFFF;padding:6px 4px;display:flex;flex-direction:column;align-items:center;justify-content:space-between;cursor:pointer;font-family:'Nunito',sans-serif;position:relative">
              <svg aria-hidden="true" width="50" height="50" viewBox="0 0 24 24" style="display:block">
                <circle cx="12" cy="12" r="12" fill="{{it.bg}}"/>
                <g transform="translate(3.6 3.6) scale(0.7)">
                  <path d="{{it.d}}" fill="{{it.c1}}"/>
                  <path d="{{it.d2}}" fill="{{it.c2}}"/>
                  <path d="{{it.line}}" fill="none" stroke="#1F1B4D" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/>
                </g>
                <sc-if value="{{it.locked}}" hint-placeholder-val="{{ false }}"><circle cx="12" cy="12" r="12" fill="#FFFFFF" opacity="0.6"/><path d="M8.5 11.5h7v6h-7zM10 11.5v-2a2 2 0 0 1 4 0v2" stroke="#1F1B4D" stroke-width="1.6" fill="none" stroke-linejoin="round"/></sc-if>
              </svg>
              <span style="font-size:13px;font-weight:800;color:#1F1B4D;line-height:1.1;text-align:center">{{it.name}}</span>
              <sc-if value="{{it.forSale}}" hint-placeholder-val="{{ true }}"><span style="display:flex;align-items:center;gap:4px;font-size:13px;font-weight:800;color:#8A5A0A"><svg aria-hidden="true" width="14" height="14" viewBox="0 0 14 14"><circle cx="7" cy="7" r="6.5" fill="url(#gold)" stroke="#C98A12"/></svg>{{it.price}}</span></sc-if>
              <sc-if value="{{it.short}}" hint-placeholder-val="{{ false }}"><span style="font-size:13px;font-weight:800;color:#5E5A80">{{it.price}} · short</span></sc-if>
              <sc-if value="{{it.locked}}" hint-placeholder-val="{{ false }}"><span style="font-size:13px;font-weight:800;color:#5E5A80">Level {{it.lvl}}</span></sc-if>
              <sc-if value="{{it.owned}}" hint-placeholder-val="{{ false }}"><span style="font-size:13px;font-weight:800;color:#2E9E67">{{it.ownedLabel}}</span></sc-if>
            </button>
          </sc-for>
        </div>
      </sc-if>

      <!-- desk: focus timer -->
      <sc-if value="{{s.isTimer}}" hint-placeholder-val="{{ false }}">
        <div style="display:flex;align-items:center;gap:16px;margin-top:12px">
          <svg width="120" height="120" viewBox="0 0 120 120" role="img" aria-label="{{s.ringLabel}}">
            <circle cx="60" cy="60" r="52" fill="#F7F4FF" stroke="#E6E0FF" stroke-width="10"/>
            <circle cx="60" cy="60" r="52" fill="none" stroke="#5B4BD6" stroke-width="10" stroke-linecap="round" stroke-dasharray="326.7" stroke-dashoffset="{{s.ringOffset}}" transform="rotate(-90 60 60)"/>
            <text x="60" y="68" text-anchor="middle" font-family="Fredoka, sans-serif" font-weight="700" font-size="24" fill="#1F1B4D">{{s.clock}}</text>
          </svg>
          <div style="flex:1;display:flex;flex-direction:column;gap:8px">
            <sc-if value="{{s.choosing}}" hint-placeholder-val="{{ true }}">
              <span style="font-size:13px;font-weight:800;color:#5E5A80">How long?</span>
              <div role="group" aria-label="Session length" style="display:flex;gap:6px">
                <sc-for list="{{lengths}}" as="L" hint-placeholder-count="3">
                  <sc-if value="{{L.on}}" hint-placeholder-val="{{ false }}"><button type="button" aria-pressed="true" onClick="{{L.pick}}" style="flex:1;height:44px;border:0;border-radius:14px;background:#5B4BD6;color:#FFFFFF;font-family:'Nunito',sans-serif;font-size:15px;font-weight:800;cursor:pointer">{{L.label}}</button></sc-if>
                  <sc-if value="{{L.off}}" hint-placeholder-val="{{ true }}"><button type="button" aria-pressed="false" onClick="{{L.pick}}" style="flex:1;height:44px;border:2px solid #DED4FF;border-radius:14px;background:#FFFFFF;color:#1F1B4D;font-family:'Nunito',sans-serif;font-size:15px;font-weight:800;cursor:pointer">{{L.label}}</button></sc-if>
                </sc-for>
              </div>
            </sc-if>
            <sc-if value="{{s.running}}" hint-placeholder-val="{{ false }}">
              <div style="display:flex;gap:6px">
                <button type="button" style="flex:1;height:44px;border:2px solid #DED4FF;border-radius:14px;background:#FFFFFF;color:#1F1B4D;font-family:'Nunito',sans-serif;font-size:15px;font-weight:800;cursor:pointer">Pause</button>
                <button type="button" style="flex:1;height:44px;border:2px solid #DED4FF;border-radius:14px;background:#FFFFFF;color:#1F1B4D;font-family:'Nunito',sans-serif;font-size:15px;font-weight:800;cursor:pointer">+5 min</button>
              </div>
            </sc-if>
          </div>
        </div>
      </sc-if>

      <!-- candle and bed: a week of focus -->
      <sc-if value="{{s.hasBars}}" hint-placeholder-val="{{ false }}">
        <svg width="350" height="118" viewBox="0 0 350 118" role="img" aria-label="Focus minutes for each of the last 7 days" style="display:block;margin-top:14px">
          <sc-for list="{{bars}}" as="b" hint-placeholder-count="7">
            <rect x="{{b.x}}" y="{{b.y}}" width="28" height="{{b.h}}" rx="8" fill="{{b.fill}}"/>
            <text x="{{b.cx}}" y="114" text-anchor="middle" font-family="Nunito, sans-serif" font-weight="800" font-size="13" fill="#5E5A80">{{b.d}}</text>
          </sc-for>
        </svg>
      </sc-if>

      <!-- fridge: the task list -->
      <sc-if value="{{s.isFridge}}" hint-placeholder-val="{{ false }}">
        <div style="display:flex;flex-direction:column;gap:8px;margin-top:12px">
          <sc-for list="{{tasks}}" as="t" hint-placeholder-count="4">
            <button type="button" onClick="{{t.toggle}}" aria-pressed="{{t.done}}" style="display:flex;align-items:center;gap:12px;width:100%;min-height:50px;box-sizing:border-box;padding:8px 14px;border:0;border-radius:18px;background:#F7F4FF;font-family:'Nunito',sans-serif;text-align:left;cursor:pointer">
              <sc-if value="{{t.done}}" hint-placeholder-val="{{ false }}">
                <svg aria-hidden="true" width="26" height="26" viewBox="0 0 20 20"><path d="M10 1l2.6 5.4 5.9.7-4.4 4 1.2 5.9L10 14.1 4.7 17l1.2-5.9-4.4-4 5.9-.7z" fill="url(#gold)" stroke="#C98A12" stroke-width="1"/></svg>
                <span style="flex-grow:1;font-size:15px;font-weight:700;color:#5E5A80;text-decoration:line-through">{{t.title}}</span>
              </sc-if>
              <sc-if value="{{t.todo}}" hint-placeholder-val="{{ true }}">
                <svg aria-hidden="true" width="26" height="26" viewBox="0 0 20 20"><rect x="2" y="3" width="16" height="16" rx="2" fill="{{t.fill}}" stroke="#C9BDEB"/><circle cx="10" cy="4" r="2.4" fill="#F06FA8"/></svg>
                <span style="flex-grow:1;font-size:15px;font-weight:800;color:#1F1B4D">{{t.title}}</span>
              </sc-if>
              <span style="font-size:13px;font-weight:800;color:#5E5A80;white-space:nowrap">+15 XP · +3</span>
            </button>
          </sc-for>
          <form onSubmit="{{noSubmit}}" style="display:flex;gap:8px">
            <label for="roomNewTask" style="position:absolute;width:1px;height:1px;overflow:hidden;clip:rect(0 0 0 0)">New task</label>
            <input id="roomNewTask" type="text" placeholder="Pin a new note…" style="flex:1;min-width:0;height:50px;box-sizing:border-box;border-radius:18px;border:2px dashed #B9ABF7;background:#FFFFFF;padding:0 14px;font-family:'Nunito',sans-serif;font-size:16px;font-weight:700;color:#1F1B4D">
            <button type="submit" aria-label="Add task" style="width:50px;height:50px;border:0;border-radius:18px;background:#5B4BD6;display:flex;align-items:center;justify-content:center;cursor:pointer">
              <svg aria-hidden="true" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#FFFFFF" stroke-width="2.8" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>
            </button>
          </form>
        </div>
      </sc-if>

      <!-- wardrobe: what Mochi owns -->
      <sc-if value="{{s.isWardrobe}}" hint-placeholder-val="{{ false }}">
        <p style="margin:12px 0 6px;font-size:13px;font-weight:800;color:#5E5A80">Colours you own</p>
        <div style="display:flex;gap:6px;flex-wrap:wrap">
          <sc-for list="{{colors}}" as="c" hint-placeholder-count="2">
            <button type="button" onClick="{{c.pick}}" aria-pressed="{{c.on}}" aria-label="{{c.label}}" style="width:48px;height:48px;border:0;padding:0;border-radius:24px;background:transparent;cursor:pointer">
              <svg aria-hidden="true" width="48" height="48" viewBox="0 0 48 48">
                <sc-if value="{{c.on}}" hint-placeholder-val="{{ false }}"><circle cx="24" cy="24" r="22.5" fill="none" stroke="#5B4BD6" stroke-width="3"/></sc-if>
                <circle cx="24" cy="24" r="17" fill="{{c.main}}"/>
              </svg>
            </button>
          </sc-for>
        </div>
        <p style="margin:12px 0 6px;font-size:13px;font-weight:800;color:#5E5A80">Things to wear</p>
        <div style="display:flex;gap:8px;flex-wrap:wrap">
          <sc-for list="{{wear}}" as="h" hint-placeholder-count="3">
            <sc-if value="{{h.on}}" hint-placeholder-val="{{ false }}"><button type="button" aria-pressed="true" onClick="{{h.pick}}" style="flex:1;min-width:90px;height:48px;border:0;border-radius:16px;background:#5B4BD6;color:#FFFFFF;font-family:'Nunito',sans-serif;font-size:14px;font-weight:800;cursor:pointer">{{h.label}}</button></sc-if>
            <sc-if value="{{h.off}}" hint-placeholder-val="{{ true }}"><button type="button" aria-pressed="false" onClick="{{h.pick}}" style="flex:1;min-width:90px;height:48px;border:2px solid #DED4FF;border-radius:16px;background:#FFFFFF;color:#1F1B4D;font-family:'Nunito',sans-serif;font-size:14px;font-weight:800;cursor:pointer">{{h.label}}</button></sc-if>
          </sc-for>
        </div>
      </sc-if>

      <!-- locker: pause strength -->
      <sc-if value="{{s.isWeather}}" hint-placeholder-val="{{ false }}">
        <p style="margin:12px 0 6px;font-size:13px;font-weight:800;color:#5E5A80">Preview the weather</p>
        <div role="group" aria-label="Weather preview" style="display:grid;grid-template-columns:repeat(4,1fr);gap:8px">
          <sc-for list="{{weathers}}" as="wx" hint-placeholder-count="4">
            <sc-if value="{{wx.on}}" hint-placeholder-val="{{ false }}"><button type="button" aria-pressed="true" onClick="{{wx.pick}}" style="height:48px;border:0;border-radius:16px;background:#5B4BD6;color:#FFFFFF;font-family:'Nunito',sans-serif;font-size:14px;font-weight:800;cursor:pointer">{{wx.label}}</button></sc-if>
            <sc-if value="{{wx.off}}" hint-placeholder-val="{{ true }}"><button type="button" aria-pressed="false" onClick="{{wx.pick}}" style="height:48px;border:2px solid #DED4FF;border-radius:16px;background:#FFFFFF;color:#1F1B4D;font-family:'Nunito',sans-serif;font-size:14px;font-weight:800;cursor:pointer">{{wx.label}}</button></sc-if>
          </sc-for>
        </div>
      </sc-if>

      <sc-if value="{{s.isLocker}}" hint-placeholder-val="{{ false }}">
        <p style="margin:12px 0 6px;font-size:13px;font-weight:800;color:#5E5A80">Padlock (pause length)</p>
        <div role="group" aria-label="Pause strength" style="display:flex;gap:8px">
          <sc-for list="{{strengths}}" as="g" hint-placeholder-count="3">
            <sc-if value="{{g.on}}" hint-placeholder-val="{{ false }}"><button type="button" aria-pressed="true" onClick="{{g.pick}}" style="flex:1;height:52px;border:0;border-radius:16px;background:#5B4BD6;color:#FFFFFF;font-family:'Nunito',sans-serif;cursor:pointer;display:flex;flex-direction:column;align-items:center;justify-content:center"><span style="font-size:14px;font-weight:800">{{g.label}}</span><span style="font-size:13px;font-weight:700">{{g.secs}}</span></button></sc-if>
            <sc-if value="{{g.off}}" hint-placeholder-val="{{ true }}"><button type="button" aria-pressed="false" onClick="{{g.pick}}" style="flex:1;height:52px;border:2px solid #DED4FF;border-radius:16px;background:#FFFFFF;color:#1F1B4D;font-family:'Nunito',sans-serif;cursor:pointer;display:flex;flex-direction:column;align-items:center;justify-content:center"><span style="font-size:14px;font-weight:800">{{g.label}}</span><span style="font-size:13px;font-weight:700;color:#5E5A80">{{g.secs}}</span></button></sc-if>
          </sc-for>
        </div>
      </sc-if>

      <div style="display:flex;flex-direction:column;margin-top:10px">
        <sc-for list="{{s.rows}}" as="r" hint-placeholder-count="3">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:12px;min-height:44px;border-top:1.5px solid #EEEAFE">
            <span style="font-size:15px;font-weight:700;color:#5E5A80">{{r.k}}</span>
            <span style="font-size:15px;font-weight:800;color:#1F1B4D;text-align:right">{{r.v}}</span>
          </div>
        </sc-for>
      </div>
      <sc-if value="{{s.isMarks}}" hint-placeholder-val="{{ false }}"><p style="margin:6px 0 0;font-size:15px;font-weight:800"><a href="Levels.dc.html">See how Mochi grows, level by level</a></p></sc-if>

      <button type="button" onClick="{{act}}" style="margin-top:12px;width:100%;height:54px;border:0;border-radius:20px;background:#5B4BD6;color:#FFFFFF;font-family:'Fredoka',sans-serif;font-weight:600;font-size:17px;cursor:pointer">{{s.action}}</button>
    </section>
  </sc-if>
