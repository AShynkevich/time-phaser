import resvg_py
from PIL import Image, ImageDraw

# ---------------------------------------------------------
# PRIMARY ICON & OPTION 1: "Neural Chrono"
# Precision Smart Stopwatch + Radiant AI Spark Core + Neural Nodes
# ---------------------------------------------------------
svg_option_1 = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="512" height="512">
  <defs>
    <!-- Deep Obsidian & Sapphire Background -->
    <radialGradient id="bgGrad" cx="50%" cy="35%" r="75%">
      <stop offset="0%" stop-color="#172242"/>
      <stop offset="55%" stop-color="#0B1021"/>
      <stop offset="100%" stop-color="#060811"/>
    </radialGradient>

    <!-- Outer Border Subtle Highlight -->
    <linearGradient id="borderGrad" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#00F2FE" stop-opacity="0.55"/>
      <stop offset="50%" stop-color="#7B2FF7" stop-opacity="0.25"/>
      <stop offset="100%" stop-color="#FF2E93" stop-opacity="0.55"/>
    </linearGradient>

    <!-- Primary Chrono Progress Arc Gradient (Cyan to Electric Violet to Magenta) -->
    <linearGradient id="chronoArc" x1="15%" y1="10%" x2="85%" y2="90%">
      <stop offset="0%" stop-color="#00F5A0"/>
      <stop offset="35%" stop-color="#00D9F5"/>
      <stop offset="75%" stop-color="#7B2FF7"/>
      <stop offset="100%" stop-color="#FF2E93"/>
    </linearGradient>

    <!-- Metallic/Cyber Crown Gradient -->
    <linearGradient id="crownGrad" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#00F2FE"/>
      <stop offset="100%" stop-color="#4FACFE"/>
    </linearGradient>

    <!-- AI Spark & Hand Gradient -->
    <linearGradient id="sparkGrad" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#FFFFFF"/>
      <stop offset="45%" stop-color="#85F7FF"/>
      <stop offset="100%" stop-color="#C86BFF"/>
    </linearGradient>

    <!-- Inner Dial Surface -->
    <radialGradient id="dialFace" cx="50%" cy="50%" r="55%">
      <stop offset="0%" stop-color="#182344" stop-opacity="0.95"/>
      <stop offset="100%" stop-color="#090D1C" stop-opacity="0.98"/>
    </radialGradient>

    <!-- Soft Glow Filter -->
    <filter id="glow" x="-30%" y="-30%" width="160%" height="160%">
      <feGaussianBlur stdDeviation="8" result="blur"/>
      <feComposite in="SourceGraphic" in2="blur" operator="over"/>
    </filter>

    <!-- Ambient Aura Filter -->
    <filter id="ambient" x="-50%" y="-50%" width="200%" height="200%">
      <feGaussianBlur stdDeviation="28"/>
    </filter>
  </defs>

  <!-- Android Rounded Square App Icon Background -->
  <rect x="8" y="8" width="496" height="496" rx="112" fill="url(#bgGrad)" stroke="url(#borderGrad)" stroke-width="4"/>

  <!-- Ambient Backlight Auras -->
  <circle cx="256" cy="260" r="145" fill="#4FACFE" opacity="0.20" filter="url(#ambient)"/>
  <circle cx="300" cy="295" r="115" fill="#9D2BFF" opacity="0.22" filter="url(#ambient)"/>

  <!-- Subtle Background Tech Orbit Grid -->
  <circle cx="256" cy="274" r="196" fill="none" stroke="#283868" stroke-width="1.5" stroke-dasharray="6 10" opacity="0.55"/>

  <!-- Top Stopwatch Crown & Neck (Minimalist Cyber Style) -->
  <!-- Neck -->
  <rect x="242" y="84" width="28" height="24" rx="4" fill="#233362"/>
  <!-- Top Button Cap -->
  <rect x="220" y="62" width="72" height="24" rx="12" fill="url(#crownGrad)" filter="url(#glow)"/>
  <!-- Right Action Pusher (Angled at ~45 deg) -->
  <g transform="rotate(42 256 274)">
    <rect x="245" y="78" width="22" height="26" rx="5" fill="#233362"/>
    <rect x="236" y="64" width="40" height="16" rx="8" fill="#FF2E93" filter="url(#glow)"/>
  </g>

  <!-- Main Dial Base -->
  <circle cx="256" cy="274" r="168" fill="url(#dialFace)" stroke="#23325E" stroke-width="3"/>

  <!-- Unfilled Track Ring -->
  <circle cx="256" cy="274" r="146" fill="none" stroke="#1E2B52" stroke-width="22" stroke-linecap="round"/>

  <!-- Segmented Precision Time Ticks (Inner Ring) -->
  <circle cx="256" cy="274" r="118" fill="none" stroke="#374E8A" stroke-width="2.5" stroke-dasharray="4 14.5" opacity="0.7"/>

  <!-- Neural Circuit Pathways Inside Dial -->
  <g stroke="#00D9F5" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" fill="none" opacity="0.45">
    <!-- Left Neural Branch -->
    <path d="M 218 274 L 184 274 L 166 252"/>
    <path d="M 184 274 L 166 298"/>
    <!-- Bottom Neural Branch -->
    <path d="M 256 312 L 256 348 L 232 368"/>
    <path d="M 256 348 L 280 368"/>
    <!-- Top-Left Synapse -->
    <path d="M 228 246 L 194 212 L 168 212"/>
    <!-- Bottom-Right Synapse -->
    <path d="M 284 302 L 316 334 L 342 334"/>
  </g>

  <!-- Neural Synapse Nodes -->
  <g fill="#00F5A0" filter="url(#glow)">
    <circle cx="166" cy="252" r="5"/>
    <circle cx="166" cy="298" r="5"/>
    <circle cx="168" cy="212" r="5"/>
    <circle cx="232" cy="368" r="5"/>
    <circle cx="280" cy="368" r="5"/>
    <circle cx="342" cy="334" r="5" fill="#FF2E93"/>
  </g>

  <!-- Active Intelligent Timer Progress Arc (Sweeping 275 degrees from 12 o'clock) -->
  <!-- r=146 => circumference = 917.35. 275 deg = ~700px dash -->
  <circle cx="256" cy="274" r="146" fill="none"
          stroke="url(#chronoArc)" stroke-width="22" stroke-linecap="round"
          stroke-dasharray="685 920" transform="rotate(-90 256 274)"
          filter="url(#glow)"/>

  <!-- Leading Glowing Node on the Progress Ring (at ~9:15 position) -->
  <circle cx="110" cy="262" r="7" fill="#FFFFFF" filter="url(#glow)"/>

  <!-- Cardinal Hour/Minute Markers -->
  <rect x="252" y="150" width="8" height="16" rx="4" fill="#FFFFFF" opacity="0.9"/>
  <rect x="364" y="270" width="16" height="8" rx="4" fill="#00D9F5" opacity="0.8"/>
  <rect x="252" y="382" width="8" height="16" rx="4" fill="#7B2FF7" opacity="0.8"/>
  <rect x="132" y="270" width="16" height="8" rx="4" fill="#FF2E93" opacity="0.8"/>

  <!-- Precision Timer Hand Pointing to ~1:30 / 45 deg with Energy Beam -->
  <g filter="url(#glow)">
    <path d="M 256 274 L 336 194" stroke="url(#sparkGrad)" stroke-width="10" stroke-linecap="round"/>
    <circle cx="336" cy="194" r="7" fill="#FFFFFF"/>
  </g>

  <!-- Central AI Intelligence Core (4-Point AI Sparkle Star at Stopwatch Pivot) -->
  <g filter="url(#glow)">
    <!-- Outer Radiant 4-Point AI Star -->
    <path d="M 256 210
             C 262 248, 282 268, 320 274
             C 282 280, 262 300, 256 338
             C 250 300, 230 280, 192 274
             C 230 268, 250 248, 256 210 Z"
          fill="url(#sparkGrad)"/>
    <!-- Secondary Diagonal Star Rays -->
    <path d="M 256 238
             C 260 258, 270 268, 290 274
             C 270 280, 260 290, 256 310
             C 252 290, 242 280, 222 274
             C 242 268, 252 258, 256 238 Z"
          fill="#FFFFFF" transform="rotate(45 256 274)" opacity="0.85"/>
  </g>

  <!-- Center Pivot Jewel -->
  <circle cx="256" cy="274" r="10" fill="#0B1021"/>
  <circle cx="256" cy="274" r="5" fill="#00F5A0"/>

  <!-- Floating Secondary AI Micro-Spark (Top-Right of Dial) -->
  <path d="M 356 156 C 358 168, 364 174, 376 176 C 364 178, 358 184, 356 196 C 354 184, 348 178, 336 176 C 348 174, 354 168, 356 156 Z"
        fill="#00F5A0" filter="url(#glow)"/>
</svg>
"""

# ---------------------------------------------------------
# OPTION 2: "Quantum AI Hourglass"
# Futuristic Flowing Time + Neural Data Stream + AI Spark Nexus
# ---------------------------------------------------------
svg_option_2 = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="512" height="512">
  <defs>
    <radialGradient id="bg2" cx="50%" cy="40%" r="75%">
      <stop offset="0%" stop-color="#1D143B"/>
      <stop offset="55%" stop-color="#0D091D"/>
      <stop offset="100%" stop-color="#06040E"/>
    </radialGradient>

    <linearGradient id="ring2" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#00F5A0"/>
      <stop offset="50%" stop-color="#00D9F5"/>
      <stop offset="100%" stop-color="#9D2BFF"/>
    </linearGradient>

    <linearGradient id="glassTop" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#00F2FE"/>
      <stop offset="100%" stop-color="#7B2FF7"/>
    </linearGradient>

    <linearGradient id="glassBot" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#7B2FF7"/>
      <stop offset="50%" stop-color="#FF2E93"/>
      <stop offset="100%" stop-color="#FF8A00"/>
    </linearGradient>

    <linearGradient id="coreSpark2" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#FFFFFF"/>
      <stop offset="50%" stop-color="#7AF7FF"/>
      <stop offset="100%" stop-color="#FF47DA"/>
    </linearGradient>

    <filter id="glow2" x="-30%" y="-30%" width="160%" height="160%">
      <feGaussianBlur stdDeviation="8" result="b"/>
      <feComposite in="SourceGraphic" in2="b" operator="over"/>
    </filter>

    <filter id="ambient2" x="-50%" y="-50%" width="200%" height="200%">
      <feGaussianBlur stdDeviation="28"/>
    </filter>
  </defs>

  <!-- App Icon Container -->
  <rect x="8" y="8" width="496" height="496" rx="112" fill="url(#bg2)" stroke="#3B276B" stroke-width="4"/>

  <!-- Ambient Glows -->
  <circle cx="256" cy="180" r="110" fill="#00D9F5" opacity="0.22" filter="url(#ambient2)"/>
  <circle cx="256" cy="330" r="110" fill="#FF2E93" opacity="0.22" filter="url(#ambient2)"/>

  <!-- Outer Chrono Orbit Ring -->
  <circle cx="256" cy="256" r="184" fill="none" stroke="#2B1E4F" stroke-width="14"/>
  <circle cx="256" cy="256" r="184" fill="none" stroke="url(#ring2)" stroke-width="14"
          stroke-linecap="round" stroke-dasharray="780 1200" transform="rotate(-120 256 256)"
          filter="url(#glow2)"/>

  <!-- Inner Compass Tick Ring -->
  <circle cx="256" cy="256" r="152" fill="none" stroke="#6146A6" stroke-width="2" stroke-dasharray="4 14" opacity="0.6"/>

  <!-- Hourglass Geometric Frame (Top & Bottom Caps) -->
  <rect x="164" y="122" width="184" height="16" rx="8" fill="#00F5A0" filter="url(#glow2)"/>
  <rect x="164" y="374" width="184" height="16" rx="8" fill="#FF8A00" filter="url(#glow2)"/>

  <!-- Upper Hourglass Chamber (Fluid Time Matrix) -->
  <path d="M 180 138 H 332 L 274 236 C 264 252, 248 252, 238 236 Z"
        fill="url(#glassTop)" opacity="0.25" stroke="url(#glassTop)" stroke-width="6" stroke-linejoin="round"/>
  <!-- Glowing Energy Pool inside Upper Chamber -->
  <path d="M 198 168 H 314 L 268 234 C 261 244, 251 244, 244 234 Z"
        fill="url(#glassTop)" opacity="0.88"/>

  <!-- Lower Hourglass Chamber -->
  <path d="M 238 276 C 248 260, 264 260, 274 276 L 332 374 H 180 Z"
        fill="url(#glassBot)" opacity="0.25" stroke="url(#glassBot)" stroke-width="6" stroke-linejoin="round"/>
  <!-- Accumulated Intelligent Time Pyramid in Lower Chamber -->
  <path d="M 256 308 L 314 374 H 198 Z"
        fill="url(#glassBot)" opacity="0.9"/>

  <!-- Neural Nodes Orbiting the Hourglass Waist -->
  <g stroke="#00D9F5" stroke-width="2.5" opacity="0.65" fill="none">
    <path d="M 210 256 H 148 L 132 232"/>
    <path d="M 302 256 H 364 L 380 280"/>
  </g>
  <circle cx="132" cy="232" r="6" fill="#00F5A0" filter="url(#glow2)"/>
  <circle cx="380" cy="280" r="6" fill="#FF2E93" filter="url(#glow2)"/>

  <!-- Central AI Nexus Spark (Where Time Flows Through Intelligence) -->
  <g filter="url(#glow2)">
    <path d="M 256 196
             C 262 234, 278 250, 316 256
             C 278 262, 262 278, 256 316
             C 250 278, 234 262, 196 256
             C 234 250, 250 234, 256 196 Z"
          fill="url(#coreSpark2)"/>
  </g>
  <circle cx="256" cy="256" r="6" fill="#FFFFFF"/>

  <!-- Quantum Time Particles Dropping -->
  <circle cx="256" cy="296" r="4" fill="#FFFFFF" filter="url(#glow2)"/>
  <circle cx="256" cy="316" r="4" fill="#FFE47A" filter="url(#glow2)"/>
</svg>
"""

# ---------------------------------------------------------
# OPTION 3: "Adaptive Pulse Dial"
# Concentric Smart Time Rings + Predictive AI Wave + Spark Tip Hand
# ---------------------------------------------------------
svg_option_3 = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="512" height="512">
  <defs>
    <linearGradient id="bg3" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#0E1726"/>
      <stop offset="100%" stop-color="#060A12"/>
    </linearGradient>

    <linearGradient id="outerArc" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#00F2FE"/>
      <stop offset="100%" stop-color="#4FACFE"/>
    </linearGradient>

    <linearGradient id="midArc" x1="0%" y1="100%" x2="100%" y2="0%">
      <stop offset="0%" stop-color="#7F00FF"/>
      <stop offset="100%" stop-color="#E100FF"/>
    </linearGradient>

    <linearGradient id="innerArc" x1="0%" y1="0%" x2="100%" y2="100%">
      <stop offset="0%" stop-color="#00F5A0"/>
      <stop offset="100%" stop-color="#00D9F5"/>
    </linearGradient>

    <filter id="glow3" x="-30%" y="-30%" width="160%" height="160%">
      <feGaussianBlur stdDeviation="7" result="blur"/>
      <feComposite in="SourceGraphic" in2="blur" operator="over"/>
    </filter>
  </defs>

  <!-- App Icon Background -->
  <rect x="8" y="8" width="496" height="496" rx="112" fill="url(#bg3)" stroke="#1E2D4A" stroke-width="4"/>

  <!-- Subtle Cardinal Time Markers -->
  <g stroke="#334B77" stroke-width="4" stroke-linecap="round">
    <line x1="256" y1="36" x2="256" y2="54"/>
    <line x1="256" y1="458" x2="256" y2="476"/>
    <line x1="36" y1="256" x2="54" y2="256"/>
    <line x1="458" y1="256" x2="476" y2="256"/>
  </g>

  <!-- Concentric Background Tracks -->
  <circle cx="256" cy="256" r="176" fill="none" stroke="#162238" stroke-width="24"/>
  <circle cx="256" cy="256" r="136" fill="none" stroke="#162238" stroke-width="24"/>
  <circle cx="256" cy="256" r="96" fill="none" stroke="#162238" stroke-width="24"/>

  <!-- Outer Smart Ring (Hours / Macro Cycle) -->
  <circle cx="256" cy="256" r="176" fill="none" stroke="url(#outerArc)" stroke-width="24"
          stroke-linecap="round" stroke-dasharray="760 1200" transform="rotate(-90 256 256)"
          filter="url(#glow3)"/>

  <!-- Middle Smart Ring (Minutes / Focus Session) -->
  <circle cx="256" cy="256" r="136" fill="none" stroke="url(#midArc)" stroke-width="24"
          stroke-linecap="round" stroke-dasharray="540 1000" transform="rotate(-90 256 256)"
          filter="url(#glow3)"/>

  <!-- Inner Smart Ring (Seconds / AI Optimization) -->
  <circle cx="256" cy="256" r="96" fill="none" stroke="url(#innerArc)" stroke-width="24"
          stroke-linecap="round" stroke-dasharray="410 800" transform="rotate(-90 256 256)"
          filter="url(#glow3)"/>

  <!-- Clock Hands Forming an Upward Check / Precision V -->
  <path d="M 206 256 L 256 256 L 348 164" fill="none" stroke="#FFFFFF" stroke-width="14"
        stroke-linecap="round" stroke-linejoin="round" filter="url(#glow3)"/>

  <!-- Central AI Sparkle Star -->
  <path d="M 256 208
           C 260 238, 274 252, 304 256
           C 274 260, 260 274, 256 304
           C 252 274, 238 260, 208 256
           C 238 252, 252 238, 256 208 Z"
        fill="#FFFFFF" filter="url(#glow3)"/>

  <!-- AI Spark at the Tip of the Main Chrono Hand -->
  <path d="M 358 122
           C 361 142, 371 152, 391 155
           C 371 158, 361 168, 358 188
           C 355 168, 345 158, 325 155
           C 345 152, 355 142, 358 122 Z"
        fill="#00F5A0" filter="url(#glow3)"/>
</svg>
"""

# ---------------------------------------------------------
# ANDROID VECTOR DRAWABLE (Adaptive Icon Foreground 108x108dp)
# Ready to drop directly into res/drawable/ic_launcher_foreground.xml
# ---------------------------------------------------------
android_vector_drawable = """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="512"
    android:viewportHeight="512">

    <!-- Scaled into the 66dp (312px) Android Adaptive Icon Safe Zone -->
    <group
        android:pivotX="256"
        android:pivotY="256"
        android:scaleX="0.72"
        android:scaleY="0.72">

        <!-- Stopwatch Neck & Crown -->
        <path
            android:fillColor="#233362"
            android:pathData="M242,84h28v24h-28z"/>
        <path
            android:fillColor="#00F2FE"
            android:pathData="M232,62h48c6.6,0 12,5.4 12,12v0c0,6.6 -5.4,12 -12,12h-48c-6.6,0 -12,-5.4 -12,-12v0c0,-6.6 5.4,-12 12,-12z"/>

        <!-- Dial Base -->
        <path
            android:fillColor="#0E152B"
            android:strokeColor="#23325E"
            android:strokeWidth="4"
            android:pathData="M256,274m-168,0a168,168 0,1 1,336 0a168,168 0,1 1,-336 0"/>

        <!-- Track Ring -->
        <path
            android:strokeColor="#1E2B52"
            android:strokeWidth="22"
            android:pathData="M256,128a146,146 0,1 1,0 292a146,146 0,1 1,0 -292"/>

        <!-- Active Intelligent Progress Arc (270 degrees) -->
        <path
            android:strokeWidth="22"
            android:strokeLineCap="round"
            android:pathData="M256,128 A146,146 0 1,1 110,274">
            <aapt:attr name="android:strokeColor">
                <gradient
                    android:startX="140"
                    android:startY="128"
                    android:endX="380"
                    android:endY="400"
                    android:type="linear">
                    <item android:offset="0.0" android:color="#FF00F5A0"/>
                    <item android:offset="0.4" android:color="#FF00D9F5"/>
                    <item android:offset="0.8" android:color="#FF7B2FF7"/>
                    <item android:offset="1.0" android:color="#FFFF2E93"/>
                </gradient>
            </aapt:attr>
        </path>

        <!-- Neural Circuit Lines -->
        <path
            android:strokeColor="#00D9F5"
            android:strokeWidth="3"
            android:strokeLineCap="round"
            android:pathData="M218,274 L184,274 L166,252 M184,274 L166,298 M256,312 L256,348 L232,368 M256,348 L280,368"/>

        <!-- Timer Hand -->
        <path
            android:strokeColor="#85F7FF"
            android:strokeWidth="10"
            android:strokeLineCap="round"
            android:pathData="M256,274 L336,194"/>

        <!-- Central AI Sparkle Core -->
        <path
            android:fillColor="#FFFFFF"
            android:pathData="M256,210 C262,248 282,268 320,274 C282,280 262,300 256,338 C250,300 230,280 192,274 C230,268 250,248 256,210 Z"/>
    </group>
</vector>
"""

out_dir = "timer-mobile"

# Write main SVG and all 3 options
files_to_render = [
    ("ic_intelligent_timer", svg_option_1, "Option 1: Neural Chrono (Main)"),
    ("option_1_neural_chrono", svg_option_1, "Option 1: Neural Chrono"),
    ("option_2_quantum_hourglass", svg_option_2, "Option 2: Quantum Hourglass"),
    ("option_3_adaptive_pulse_dial", svg_option_3, "Option 3: Adaptive Pulse Dial"),
]

rendered = []
for name, svg_str, label in files_to_render:
    svg_path = f"{out_dir}/{name}.svg"
    png_path = f"{out_dir}/{name}.png"
    with open(svg_path, "w", encoding="utf-8") as f:
        f.write(svg_str.strip())
    png_bytes = resvg_py.svg_to_bytes(svg_string=svg_str, width=512, height=512)
    with open(png_path, "wb") as f:
        f.write(png_bytes)
    img = Image.open(png_path)
    rendered.append((name, label, img))

# Save Android VectorDrawable XML
with open(f"{out_dir}/ic_launcher_foreground.xml", "w", encoding="utf-8") as f:
    f.write(android_vector_drawable.strip())

# Create side-by-side comparison sheet of the 3 options
options_only = rendered[1:]
sheet_w = 512 * 3 + 48 * 4
sheet_h = 512 + 96
sheet = Image.new("RGBA", (sheet_w, sheet_h), (11, 15, 25, 255))

for idx, (name, label, img) in enumerate(options_only):
    x = 48 + idx * (512 + 48)
    y = 48
    sheet.paste(img, (x, y), img)

sheet.save(f"{out_dir}/preview_comparison.png")
print("Successfully generated SVG icons, PNG previews, and Android VectorDrawable in timer-mobile/")
