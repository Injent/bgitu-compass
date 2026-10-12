package ru.bgitu.app.feature.schedule

internal val scheduleCss = """
:root{--brand:#007afe;--bg:#edeef2;--card:#fff;--fg:#0c0d0f;--muted:#78797b;--stroke:#dcdcdc;--container:#f3edf7;--cat:#3b3b3b;color-scheme:light}
@media(prefers-color-scheme:dark){:root{--brand:#5696fd;--bg:#17181c;--card:#25262b;--fg:#d1d1d1;--muted:#ababab;--stroke:#36373c;--container:#3a3c41;--cat:#d1d1d1;color-scheme:dark}}
*{box-sizing:border-box}body{margin:0;background:var(--bg);color:var(--fg);font-family:Roboto,Arial,sans-serif;font-size:16px;line-height:20px}button,input{font:inherit}button{cursor:pointer;color:inherit}button:disabled{cursor:default;opacity:.38}button:focus-visible,[tabindex]:focus-visible{outline:2px solid var(--brand);outline-offset:3px}button{border:0}button:hover{filter:brightness(.97)}
.schedule{min-height:100dvh;outline:none}
.schedule-header{position:sticky;top:0;padding-top:env(safe-area-inset-top);background:color-mix(in srgb,var(--bg) 88%,transparent);backdrop-filter:blur(20px);z-index:10}
.toolbar{height:52px;margin:0 16px;display:grid;grid-template-columns:1fr auto 1fr;align-items:end}
.toolbar>.icon-button{justify-self:end}
.month-title{background:none;padding:0 0 2px;font-size:16px;font-weight:500;line-height:24px}
.month-title small{display:block;color:var(--muted);font-size:12px;line-height:16px;font-weight:500}
.text-button{background:none;padding:12px 8px;border-radius:24px;font-size:14px;font-weight:500;white-space:nowrap}
.icon-button{display:inline-flex;align-items:center;justify-content:center;width:48px;height:48px;padding:12px;background:none;border-radius:50%;flex-shrink:0}
.web-icon{display:inline-block;background:currentColor;vertical-align:middle;flex-shrink:0}
.week{padding:10px 16px;touch-action:pan-y}
.week>div>div>button{min-width:0!important;flex:1!important}
.schedule-content{padding:0 16px 90px;min-height:calc(100dvh - 146px)}
.schedule-status{background:var(--brand);color:#fff;border-radius:24px;padding:6px 16px;margin-bottom:11px;font-size:16px}
.lessons{display:flex;flex-direction:column;gap:3px;animation:appear .2s ease}
.lesson-row{display:grid;grid-template-columns:5ch 32px minmax(0,1fr);align-items:stretch}
.lesson-time{font-weight:600;font-size:16px;line-height:24px;font-variant-numeric:tabular-nums}
.lesson-time small{display:block;font-weight:500;font-size:14px;line-height:20px;color:var(--muted)}
.timeline{width:6px;justify-self:center;position:relative;background:var(--stroke)}
.timeline.active{background:linear-gradient(to bottom,var(--brand) var(--progress),var(--stroke) var(--progress))}
.timeline-dot{position:absolute;top:0;left:-3px;width:12px;height:12px;border-radius:50%;background:var(--stroke);border:3px solid var(--bg)}
.timeline-dot.short-break{top:50%}
.timeline.active .timeline-dot{background:var(--brand)}
.lesson-row:last-child .timeline{mask-image:linear-gradient(#000 65%,transparent)}
.lesson-card{background:var(--card);border-radius:4px;overflow:hidden}
.lesson-card.first{border-top-left-radius:20px;border-top-right-radius:20px}
.lesson-card.last{border-bottom-left-radius:20px;border-bottom-right-radius:20px}
.lesson-summary{display:flex;width:100%;text-align:left;background:none;padding:12px;gap:8px}
.lesson-summary:disabled{opacity:1}
.lesson-main{flex:1;min-width:0}
.subject{letter-spacing:.5px;font-size:16px;line-height:20px;overflow-wrap:anywhere}
.lesson-detail{display:flex;align-items:baseline;gap:4px;font-size:14px;color:var(--muted);line-height:20px}
.lesson-detail .web-icon{align-self:center}
.lesson-aside{display:flex;flex-direction:column;justify-content:space-between;align-items:flex-end;gap:10px}
.lesson-type{display:inline-flex;align-items:center;gap:4px;font-size:14px;line-height:14px;font-weight:500;border-radius:30px;padding:3px 5px;background:var(--container);color:var(--muted)}
.expand-arrow{color:var(--muted);transition:transform .2s}
.lesson-expanded{padding:0 12px 12px;animation:appear .2s}
.teacher-full{border-top:1px dashed var(--stroke);padding:12px 0 3px;font-size:14px}
.progress-label{display:flex;align-items:center;justify-content:space-between;font-size:12px;font-weight:600}
.time-progress{height:5px;background:var(--bg);border-radius:6px;overflow:hidden}
.time-progress>div{background:var(--brand);height:100%;transition:width 1s linear}
.group-bar{position:fixed;bottom:calc(10px + env(safe-area-inset-bottom));left:16px;right:16px;border:1px solid var(--stroke);border-radius:24px;background:var(--card);display:flex;align-items:center;justify-content:center;padding:4px;z-index:10}
.group-name{position:relative;padding:12px 16px;font-size:14px;font-weight:500}
.group-name:after{content:'';position:absolute;bottom:0;width:32px;height:4px;background:var(--brand);border-radius:4px;left:calc(50% - 16px)}
.group-bar .icon-button{position:absolute;right:4px}
.empty-state{min-height:calc(100dvh - 240px);display:flex;flex-direction:column;align-items:center;justify-content:center;text-align:center}
.empty-state h2{font-size:16px;line-height:24px;font-weight:500;width:250px;margin:20px 0 0}
.empty-state p{max-width:300px;color:var(--muted);font-size:14px}
.illustration{width:192px;height:192px;color:var(--cat)}
.sleeping-cat{width:200px;height:250px;position:relative;display:flex;align-items:flex-end;justify-content:center;color:var(--cat)}
.sleeping-cat>.web-icon{height:125px!important;animation:breathe 1.2s ease-in-out infinite alternate;transform-origin:bottom}
.sleep-z{position:absolute;left:70%;bottom:85px;font-size:26px;font-weight:700;opacity:0;animation:sleep 3s linear infinite}
.center-actions{text-align:center}
.loading{height:calc(100dvh - 240px);display:grid;place-items:center}
.spinner{width:40px;height:40px;border:4px solid var(--stroke);border-top-color:var(--brand);border-radius:50%;animation:spin 1s linear infinite}
.modal-backdrop{position:fixed;inset:0;z-index:100;background:#0008;display:grid;place-items:center;padding:20px}
.calendar-dialog{width:min(360px,100%);padding:24px;border-radius:28px;background:var(--card);box-shadow:0 12px 48px #0003}
.calendar-dialog h2{font-size:20px;margin:0 0 16px}
.calendar-heading{display:flex;align-items:center;justify-content:space-between}
.calendar-grid{display:grid;grid-template-columns:repeat(7,1fr);gap:2px;text-align:center}
.calendar-grid small{color:var(--muted);padding:10px 0}
.calendar-day{aspect-ratio:1;border-radius:50%;background:none;font-size:14px}
.calendar-day.today{box-shadow:inset 0 0 0 1px var(--brand)}
.calendar-day.selected{background:var(--brand);color:white}
.calendar-actions{display:flex;justify-content:flex-end;gap:12px;margin-top:16px;color:var(--brand)}
@keyframes spin{to{transform:rotate(360deg)}}
@keyframes breathe{to{transform:scaleY(1.03)}}
@keyframes sleep{from{opacity:0;transform:translate(0,0) rotate(15deg)}30%{opacity:1}to{opacity:0;transform:translate(-25px,-140px) rotate(-20deg)}}
@keyframes appear{from{opacity:.2;transform:scale(.95)}to{opacity:1;transform:scale(1)}}
@media(prefers-reduced-motion:reduce){*,*:before,*:after{animation:none!important;transition:none!important}}
""".trimIndent()
