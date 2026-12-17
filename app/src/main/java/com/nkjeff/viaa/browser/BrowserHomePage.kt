package com.nkjeff.viaa.browser

internal object BrowserHomePage {
    val html: String = """
        <!doctype html>
        <html lang="zh-CN">
        <head>
          <meta charset="utf-8">
          <meta name="viewport" content="width=device-width, initial-scale=1">
          <meta name="color-scheme" content="dark">
          <title>Viaa Lite</title>
          <style>
            :root { color-scheme: dark; }
            * { box-sizing: border-box; }
            body {
              margin: 0; min-height: 100vh; display: grid; place-items: center;
              padding: 28px; background: #101114; color: #f2f3f5;
              font-family: sans-serif;
            }
            main { width: min(100%, 420px); text-align: center; }
            .brand { font-size: 34px; font-weight: 650; letter-spacing: .04em; }
            .subtitle { margin-top: 12px; color: #9aa0aa; font-size: 14px; }
            .tip {
              margin: 34px auto 0; padding: 16px; border: 1px solid #292c33;
              border-radius: 16px; color: #b8bdc7; font-size: 13px; line-height: 1.7;
              background: #191b20;
            }
          </style>
        </head>
        <body>
          <main>
            <div class="brand">Viaa Lite</div>
            <div class="subtitle">轻一点，专注浏览。</div>
            <div class="tip">在上方地址栏输入网址或关键词<br>即可开始浏览。</div>
          </main>
        </body>
        </html>
    """.trimIndent()
}
