// Disalin dari desain Stitch (code.html)
module.exports = Object.assign({
  "theme": {
    "extend": {
      "colors": {
        "primary": "#00652C",
        "on-primary": "#FFFFFF",
        "primary-container": "#15803D",
        "on-primary-container": "#D3FFD5",
        "secondary": "#436648",
        "on-secondary": "#FFFFFF",
        "secondary-container": "#C4EDC6",
        "on-secondary-container": "#14371D",
        "tertiary": "#97344A",
        "on-tertiary": "#FFFFFF",
        "tertiary-container": "#B64C62",
        "on-tertiary-container": "#FFF1F1",
        "error": "#BA1A1A",
        "on-error": "#FFFFFF",
        "error-container": "#FFDAD6",
        "on-error-container": "#93000A",
        "warning": "#B45309",
        "on-warning": "#FFFFFF",
        "warning-container": "#FEF3C7",
        "on-warning-container": "#78350F",
        "background": "#F6FBF2",
        "on-background": "#181D17",
        "surface": "#F6FBF2",
        "surface-dim": "#D6DCD3",
        "surface-bright": "#F6FBF2",
        "surface-container-lowest": "#FFFFFF",
        "surface-container-low": "#F0F5EC",
        "surface-container": "#EAEFE6",
        "surface-container-high": "#E4EAE1",
        "surface-container-highest": "#DFE4DB",
        "on-surface": "#181D17",
        "surface-variant": "#DAE6D7",
        "on-surface-variant": "#3F493F",
        "outline": "#6F7A6E",
        "outline-variant": "#BECABC",
        "inverse-surface": "#2C322C",
        "inverse-on-surface": "#EDF2E9",
        "inverse-primary": "#79DB8D",
        "shadow": "#000000",
        "scrim": "#000000"
      },
      "borderRadius": {
        "sm": "8px",
        "DEFAULT": "12px",
        "md": "12px",
        "lg": "16px",
        "xl": "24px",
        "full": "9999px"
      },
      "spacing": {
        "gutter-xs": "4px",
        "gutter-2xs": "8px",
        "gutter-sm": "12px",
        "gutter-md": "16px",
        "gutter-lg": "24px",
        "gutter-xl": "32px",
        "section": "24px",
        "page-margin": "16px"
      },
      "fontFamily": {
        "display": [
          "\"Wix Madefor Display\"",
          "sans-serif"
        ],
        "headline": [
          "\"Wix Madefor Display\"",
          "sans-serif"
        ],
        "title": [
          "\"Instrument Sans\"",
          "sans-serif"
        ],
        "body": [
          "\"Instrument Sans\"",
          "sans-serif"
        ],
        "label": [
          "\"Instrument Sans\"",
          "sans-serif"
        ],
        "mono": [
          "\"Spline Sans Mono\"",
          "monospace"
        ]
      },
      "fontSize": {
        "display-lg": [
          "36px",
          {
            "lineHeight": "42px",
            "letterSpacing": "-0.5px",
            "fontWeight": "700"
          }
        ],
        "display-lg-mobile": [
          "28px",
          {
            "lineHeight": "34px",
            "letterSpacing": "-0.25px",
            "fontWeight": "700"
          }
        ],
        "headline-lg": [
          "28px",
          {
            "lineHeight": "34px",
            "letterSpacing": "-0.25px",
            "fontWeight": "700"
          }
        ],
        "headline-lg-mobile": [
          "22px",
          {
            "lineHeight": "28px",
            "letterSpacing": "-0.2px",
            "fontWeight": "700"
          }
        ],
        "headline-md": [
          "20px",
          {
            "lineHeight": "26px",
            "letterSpacing": "-0.1px",
            "fontWeight": "600"
          }
        ],
        "title-lg": [
          "18px",
          {
            "lineHeight": "24px",
            "letterSpacing": "0px",
            "fontWeight": "600"
          }
        ],
        "title-md": [
          "15px",
          {
            "lineHeight": "20px",
            "letterSpacing": "0px",
            "fontWeight": "600"
          }
        ],
        "body-lg": [
          "15px",
          {
            "lineHeight": "22px",
            "letterSpacing": "0px",
            "fontWeight": "400"
          }
        ],
        "body-md": [
          "13px",
          {
            "lineHeight": "18px",
            "letterSpacing": "0px",
            "fontWeight": "400"
          }
        ],
        "label-lg": [
          "14px",
          {
            "lineHeight": "18px",
            "letterSpacing": "0.1px",
            "fontWeight": "600"
          }
        ],
        "label-md": [
          "12px",
          {
            "lineHeight": "16px",
            "letterSpacing": "0.2px",
            "fontWeight": "500"
          }
        ],
        "label-sm": [
          "12px",
          {
            "lineHeight": "14px",
            "letterSpacing": "0.2px",
            "fontWeight": "500"
          }
        ],
        "mono-md": [
          "12px",
          {
            "lineHeight": "16px",
            "letterSpacing": "0px",
            "fontWeight": "500"
          }
        ]
      },
      "transitionDuration": {
        "state-change": "100ms",
        "surface-enter": "220ms",
        "surface-exit": "150ms"
      },
      "transitionDelay": {
        "state-change": "0ms",
        "surface-enter": "0ms",
        "surface-exit": "0ms"
      },
      "transitionTimingFunction": {
        "state-change": "ease-out",
        "surface-enter": "cubic-bezier(0.2, 0, 0, 1)",
        "surface-exit": "cubic-bezier(0.3, 0, 1, 1)"
      }
    }
  }
}, {
  content: [__dirname + '/index.html', __dirname + '/app.js'],
  plugins: [require('@tailwindcss/forms')]
});
