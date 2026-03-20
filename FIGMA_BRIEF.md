# Shadow Strike — Figma AI Design Brief

---

## 1. Art Style & Color Palette

**Art Style:**  
Flat-modern with subtle depth—think minimalist Japanese ink aesthetics meets neon-lit arcade. No gradients on UI elements themselves; use solid shapes with geometric precision. Game artwork (dojo backgrounds, beams, ninja) features bold black silhouettes against deep jewel-tone backgrounds, with glowing neon accents. All UI panels use clean rectangles with 8px corner radius, 2px border strokes, and layered depth via subtle drop shadows (0 2px 8px rgba(0,0,0,0.6)).

**Primary Color Palette:**
- **Deep Void Black:** `#0D0D0D` (dominant background)
- **Electric Cyan:** `#00D9FF` (primary accent, beam glow, active states)
- **Crimson Red:** `#E63946` (danger, combo counter, warning highlights)
- **Soft Platinum:** `#E8E8E8` (text, borders, inactive UI)

**Accent Colors:**
- **Gold/Scroll Reward:** `#FFD700` (currency, achievement, unlock indicators)
- **Deep Purple Glow:** `#6A0572` (secondary depth, inactive beam patterns in tutorials)

**Font Mood & Weight:**  
Sans-serif, geometric, futuristic. Use **Roboto Bold (weight 700)** for titles and labels (convey urgency and arcade energy). Use **Roboto Medium (weight 500)** for body text and button labels (clarity, readability at small sizes). All text rendered at 8px minimum baseline for legibility on mobile; apply subtle text shadows (1px drop, black 80% opacity) for contrast against complex backgrounds.

---

## 2. App Icon — icon_512.png (512×512px)

**Background:**  
Radial gradient from `#1A1A2E` (center) to `#0D0D0D` (edges). Subtle diagonal geometric pattern overlay at 8% opacity (repeating 45° lines, 4px spacing, `#00D9FF`) to suggest motion and electricity without overwhelming the design.

**Central Symbol:**  
A stylized **silhouette of a ninja in a wide stance** (feet planted, arms extended in a defensive pose), rendered as a solid black shape (`#000000`) centered in the icon. The ninja's body occupies approximately 280×300px. Two **glowing cyan arcs** (`#00D9FF`, 6px stroke, no fill) curve around the ninja's left and right sides—representing incoming beam patterns that the ninja is evading. These arcs extend 20px beyond the ninja's shoulders.

**Glow & Shadow Effects:**  
- Inner shadow on the ninja silhouette: 3px offset, `#6A0572` at 40% opacity, 6px blur (creates depth, suggests shadow reflection off dark walls).
- Outer glow around the cyan beam arcs: 12px blur radius, `#00D9FF` at 60% opacity (conveys danger and energy).
- Subtle highlight line along the ninja's top edge: 2px stroke, `#E8E8E8` at 25% opacity (suggests lighting from above, arcade aesthetic).

**Safe Zone:**  
All artwork (ninja + arcs + glows) remains within the central 400×400px bounding box. Corner radius safe zone respected.

**Overall Mood:**  
Bold, energetic, instantly readable at thumbnail size. The ninja silhouette communicates "dodge/evasion" immediately; the cyan arcs communicate "danger/reflex." High contrast black-on-gradient ensures visibility on both light and dark home screens.

---

## 3. UI Screens (480×854 portrait)

### Screen 1: MainMenuScreen

**A) BACKGROUND IMAGE (ui/main_menu.png | 480×854px):**

The background is a **vertical parallax scene** suggesting a dojo at dusk. Bottom layer: solid `#0D0D0D` (void black) occupying the lower 60% of the screen. Middle layer: silhouettes of a dojo roof line and hanging lanterns (simplified geometry, `#1A1A2E` fill with 1px `#00D9FF` outline) positioned at y=450px, spanning full width. Top layer: three soft vertical beams of cyan light (`#00D9FF` at 15% opacity, 40px width, 120px spacing) emanating from above, creating atmospheric depth. A decorative banner frame (80×240px, `#1A1A2E` fill, 2px `#00D9FF` stroke) is centered at top-Y=140px—leave interior blank for title text. Below the banner, a 360×4px horizontal divider line in `#00D9FF` sits at y=400px. Bottom third features a subtle geometric grid pattern (2px spacing, `#00D9FF` at 8% opacity) as a base visual anchor. No buttons, no text—pure atmosphere.

**B) BUTTON LAYOUT (code-rendered):**

```
Game Title (e.g. "SHADOW STRIKE") | top-Y=160px | x=centered | size=340×60
Subtitle (e.g. "REFLEX ARCADE") | top-Y=225px | x=centered | size=280×28
PLAY | top-Y=480px | x=centered | size=280×56
LEADERBOARD | top-Y=555px | x=centered | size=280×56
SHOP | top-Y=630px | x=centered | size=280×56
SETTINGS | top-Y=705px | x=centered | size=280×56
HOW TO PLAY | top-Y=780px | x=centered | size=280×56
```

---

### Screen 2: DojoSelectScreen

**A) BACKGROUND IMAGE (ui/dojo_select.png | 480×854px):**

Dark dojo interior with three vertical sections, each representing one difficulty tier. Background base: gradient from `#0D0D0D` (top) to `#1A1A2E` (bottom). Three equal card frames (140×180px each, 2px `#00D9FF` stroke, `#0D0D0D` fill) are stacked vertically at x=centered, with top positions at y=200px, y=420px, and y=640px respectively—leave interiors completely blank (code will render dojo names, difficulty icons, and difficulty labels). Between each card: 1px divider line in `#00D9FF` at 15% opacity. Top banner (360×50px, 2px `#E8E8E8` stroke, `#1A1A2E` fill) at y=100px, centered—leave blank for section header. Ambient effect: three soft glowing orbs (`#E63946`, 40px diameter, 20% opacity) positioned behind the cards at varying depths to suggest danger/progression.

**B) BUTTON LAYOUT (code-rendered):**

```
Page Title (e.g. "SELECT DOJO") | top-Y=110px | x=centered | size=300×36
Bamboo Maze [Card Interior] | top-Y=210px | x=centered | size=140×160
Bamboo Maze Difficulty Label | top-Y=380px | x=centered | size=140×24
Shadow Sanctum [Card Interior] | top-Y=430px | x=centered | size=140×160
Shadow Sanctum Difficulty Label | top-Y=600px | x=centered | size=140×24
Void Chamber [Card Interior] | top-Y=650px | x=centered | size=140×160
Void Chamber Difficulty Label | top-Y=820px | x=centered | size=140×24
BACK | top-Y=30px | x=left@20px | size=100×44
```

---

### Screen 3: BambooScreen (Dojo 1 — Gameplay)

**A) BACKGROUND IMAGE (ui/game_bamboo.png | 480×854px):**

A serene bamboo dojo interior at night. Background: vertical gradient from `#2D4059` (top, deep blue) to `#0D0D0D` (bottom). Left and right edges: subtle bamboo stalk silhouettes (`#1A1A2E` fill, 60px width each edge) suggesting walls. Center play area (360px width, full height): clean void for ninja sprite and beam animations. Ambient decoration: three glowing rectangular panels (2px `#00D9FF` stroke, empty fill) positioned at y=80px (stats banner), y=760px (combo counter banner), and y=810px (score banner), all 360px wide, 40px tall each, centered. Upper-left corner: 60×40px empty frame for lives/health indicator. Upper-right corner: 60×40px empty frame for scroll counter. A thin horizontal glow line (`#00D9FF`, 1px, 20% opacity) at y=100px and y=750px divides gameplay area from UI zones. No buttons rendered in image—pure gameplay canvas.

**B) BUTTON LAYOUT (code-rendered):**

```
Lives/Health Display [Frame] | top-Y=85px | x=right@20px | size=60×40
Scroll Counter [Frame] | top-Y=85px | x=left@20px | size=60×40
Current Combo Display | top-Y=765px | x=centered | size=360×36
Current Score Display | top-Y=815px | x=centered | size=360×36
PAUSE Button | top-Y=30px | x=right@20px | size=50×50
```

---

### Screen 4: SanctumScreen (Dojo 2 — Gameplay)

**A) BACKGROUND IMAGE (ui/game_sanctum.png | 480×854px):**

Complex shadow sanctum with interlocking architectural elements. Background: vertical gradient from `#1A0E2E` (deep purple top) to `#0D0D0D` (black bottom). Layered depth: silhouettes of ornate doorways and pillars (`#2D1B4E` fill, 1px `#6A0572` outline) scattered at y=150px, y=400px, y=650px—positioned off-center to frame the play area. Center play zone (360px width): clear void. Decorative ambient: four 2px `#00D9FF` cross-hatch patterns (small grids, 80×80px each, 5% opacity) positioned at corners and center edges, suggesting magical wards. Top banner (360×50px, 2px `#6A0572` stroke, `#1A1A2E` fill) at y=80px for stats—leave blank. Bottom banner (360×50px, 2px `#00D9FF` stroke, `#1A1A2E` fill) at y=750px for combo/score—leave blank. No interactive elements in image.

**B) BUTTON LAYOUT (code-rendered):**

```
Lives/Health Display [Frame] | top-Y=85px | x=right@20px | size=60×40
Scroll Counter [Frame] | top-Y=85px | x=left@20px | size=60×40
Current Combo Display | top-Y=765px | x=centered | size=360×36
Current Score Display | top-Y=815px | x=centered | size=360×36
PAUSE Button | top-Y=30px | x=right@20px | size=50×50
```

---

### Screen 5: VoidScreen (Dojo 3 — Gameplay)

**A) BACKGROUND IMAGE (ui/game_void.png | 480×854px):**

Chaotic void chamber with high-energy visual intensity. Background: animated-ready (static image): radial gradient from `#0D0D0D` (center) to `#000000` (edges). Foreground: dense geometric particle-like shapes (small 4–8px triangles and circles, `#E63946` at 10% opacity, scattered across full screen) suggesting chaotic energy or unstable reality. Four diagonal energy bands (`#00D9FF`, 8px width each, 25% opacity, 45° angle) sweep from corners toward center, creating a sense of movement and danger. Center play zone (360px width): left completely clear for gameplay. Top/bottom: identical decorative frames (360×50px, 2px `#E63946` stroke, `#0D0D0D` fill) at y=80px and y=750px—leave blank for UI. Small accent glows (`#6A0572`, 15% opacity, 20px diameter) scattered asymmetrically as atmosphere. High visual chaos and urgency tone. No buttons or text in image.

**B) BUTTON LAYOUT (code-rendered):**

```
Lives/Health Display [Frame] | top-Y=85px | x=right@20px | size=60×40
Scroll Counter [Frame] | top-Y=85px | x=left@20px | size=60×40
Current Combo Display | top-Y=765px | x=centered | size=360×36
Current Score Display | top-Y=815px | x=centered | size=360×36
PAUSE Button | top-Y=30px | x=right@20px | size=50×50
```

---

### Screen 6: GameOverScreen

**A) BACKGROUND IMAGE (ui/game_over.png | 480×854px):**

Post-game reflection scene. Background: vertical gradient from `#1A1A2E` (top) through `#0D0D0D` (middle) to `#000000` (bottom). Center: large decorative frame (340×320px, 3px `#E63946` stroke, `#0D0D0D` fill) positioned at y=180px—leave interior blank (code will render final stats, score breakdown, scrolls earned). Below the frame: another decorative panel (340×80px, 2px `#00D9FF` stroke, `#0D0D0D` fill) at y=520px for action button prompts—leave blank. Ambient effects: two vertical glow lines (`#E63946`, 1px width, 15% opacity) on left and right edges of the main frame, extending full height. Three soft accent circles (`#FFD700`, 30px diameter, 12% opacity) positioned at y=150px, y=400px, y=700px as decorative rewards suggestion. Top banner area (360×60px) at y=80px with 2px `#E8E8E8` stroke, `#1A1A2E` fill—leave blank for "GAME OVER" title.

**B) BUTTON LAYOUT (code-rendered):**

```
GAME OVER Title | top-Y=95px | x=centered | size=300×48
Final Score Label & Value | top-Y=190px | x=centered | size=320×40
Combo Multiplier Label & Value | top-Y=245px | x=centered | size=320×40
Scrolls Earned Label & Value | top-Y=300px | x=centered | size=320×40
Bonus/Achievements [if any] | top-Y=355px | x=centered | size=320×100
PLAY AGAIN | top-Y=580px | x=centered | size=280×56
MAIN MENU | top-Y=655px | x=centered | size=280×56
SHARE Score | top-Y=730px | x=centered | size=280×56
```

---

### Screen 7: LeaderboardScreen

**A) BACKGROUND IMAGE (ui/leaderboard.png | 480×854px):**

Leaderboard hall of champions aesthetic. Background: vertical gradient from `#0D0D0D` (top) to `#1A0E2E` (bottom). Top section: a 360×80px decorative banner (2px `#FFD700` stroke, `#1A1A2E` fill) at y=80px, leave blank for title. Leaderboard list area (360×520px, 2px `#00D9FF` stroke, `#0D0D0D` fill) positioned at y=180px—leave interior completely blank (code renders 10 rows). Subtle visual separator: thin horizontal divider lines (`#00D9FF`, 1px, 20% opacity) at y=220px, y=260px, y=300px, etc. (spacing suggests 10 rows but drawn at reduced opacity). Right edge accent: 3px vertical strip (`#E63946` at 10% opacity) along x=465px for visual direction. Bottom banner (360×50px, 2px `#00D9FF` stroke, `#1A1A2E` fill) at y=720px for action prompts—leave blank.

**B) BUTTON LAYOUT (code-rendered):**

```
Leaderboard Title | top-Y=100px | x=centered | size=300×56
Rank (Header) | top-Y=190px | x=left@30px | size=40×32
Player Name (Header) | top-Y=190px | x=left@120px | size=180×32
Score (Header) | top-Y=190px | x=right@30px | size=80×32
[Leaderboard Row 1] Rank/Name/Score | top-Y=230px | x=centered | size=320×40
[Leaderboard Row 2] Rank/Name/Score | top-Y=270px | x=centered | size=320×40
[Leaderboard Row 3] Rank/Name/Score | top-Y=310px | x=centered | size=320×40
[Leaderboard Row 4] Rank/Name/Score | top-Y=350px | x=centered | size=320×40
[Leaderboard Row 5] Rank/Name/Score | top-Y=390px | x=centered | size=320×40
[Leaderboard Row 6] Rank/Name/Score | top-Y=430px | x=centered | size=320×40
[Leaderboard Row 7] Rank/Name/Score | top-Y=470px | x=centered | size=320×40
[Leaderboard Row 8] Rank/Name/Score | top-Y=510px | x=centered | size=320×40
[Leaderboard Row 9] Rank/Name/Score | top-Y=550px | x=centered | size=320×40
[Leaderboard Row 10] Rank/Name/Score | top-Y=590px | x=centered | size=320×40
BACK | top-Y=30px | x=left@20px | size=100×44
REFRESH | top-Y=740px | x=centered | size=280×56
```

---

### Screen 8: ShopScreen

**A) BACKGROUND IMAGE (ui/shop.png | 480×854px):**

Mystical ninja shop interior. Background: vertical gradient from `#1A1A2E` (top) to `#0D0D0D` (bottom). Left wall: decorative shelving suggestion—four horizontal `#00D9FF` lines (2px, 20% opacity) at y=200px, y=350px, y=500px, y=650px, spanning x=20px to x=180px, suggesting shop shelves. Right side: empty space for scroll counter/currency display. Center: grid of six 90×140px product card frames (2px `#00D9FF` stroke, `#0D0D0D` fill) arranged in two columns (3 rows), positioned at x=left@30px and x=right@30px, with top positions at y=220px, y=400px, y=580px. Leave all card interiors blank (code renders ninja skin previews, prices, "OWNED" or "PURCHASE" labels). Top banner (360×60px, 2px `#FFD700` stroke, `#1A1A2E` fill) at y=80px—leave blank for "SHOP" title. Bottom area (360×50px, 2px `#E8E8E8` stroke, `#1A1A2E` fill) at y=770px for scroll balance display—leave blank.

**B) BUTTON LAYOUT (code-rendered):**

```
SHOP Title | top-Y=95px | x=centered | size=300×48
Scroll Balance Label | top-Y=35px | x=right@20px | size=120×40
[Skin Card 1 - Top Left] | top-Y=220px | x=left@30px | size=180×140
[Skin Card 1 Price/Button] | top-Y=370px | x=left@30px | size=180×48
[Skin Card 2 - Top Right] | top-Y=220px | x=right@30px | size=180×140
[Skin Card 2 Price/Button] | top-Y=370px | x=right@30px | size=180×48
[Skin Card 3 - Middle Left] | top-Y=420px | x=left@30px | size=180×140
[Skin Card 3 Price/Button] | top-Y=570px | x=left@30px | size=180×48
[Skin Card 4 - Middle Right] | top-Y=420px | x=right@30px | size=180×140
[Skin Card 4 Price/Button] | top-Y=570px | x=right@30px | size=180×48
[Skin Card 5 - Bottom Left] | top-Y=620px | x=left@30px | size=180×140
[Skin Card 5 Price/Button] | top-Y=770px | x=left@30px | size=180×48
[Skin Card 6 - Bottom Right] | top-Y=620px | x=right@30px | size=180×140
[Skin Card 6 Price/Button] | top-Y=770px | x=right@30px | size=180×48
BACK | top-Y=30px | x=left@20px | size=100×44
```

---

### Screen 9: SettingsScreen

**A) BACKGROUND IMAGE (ui/settings.png | 480×854px):**

Clean, minimal settings interface. Background: vertical gradient from `#0D0D0D` (top) to `#1A1A2E` (bottom). Center-aligned settings list area: six toggle/option card frames (340×60px each, 2px `#00D9FF` stroke, `#0D0D0D` fill) stacked vertically starting at y=160px with 20px spacing between (y=160, y=240, y=320, y=400, y=480, y=560). Leave all interiors blank (code renders setting labels and toggle switches or input fields). Top banner (360×60px, 2px `#E8E8E8` stroke, `#1A1A2E` fill) at y=80px—leave blank for title. Bottom disclaimer area (340×100px, 1px `#E8E8E8` stroke, `#0D0D0D` fill) at y=680px—leave blank for credits/version info. Subtle accent: thin vertical lines (`#6A0572`, 1px, 15% opacity) at x=20px and x=460px full height.

**B) BUTTON LAYOUT (code-rendered):**

```
SETTINGS Title | top-Y=95px | x=centered | size=300×48
Sound Toggle Label | top-Y=165px | x=left@40px | size=200×48
Sound Toggle Switch | top-Y=175px | x=right@40px | size=60×32
Music Toggle Label | top-Y=245px | x=left@40px | size=200×48
Music Toggle Switch | top-Y=255px | x=right@40px | size=60×32
Difficulty Preset Label | top-Y=325px | x=left@40px | size=200×48
Difficulty Preset Dropdown | top-Y=335px | x=right@40px | size=120×32
Vibration Toggle Label | top-Y=405px | x=left@40px | size=200×48
Vibration Toggle Switch | top-Y=415px | x=right@40px | size=60×32
Language Label | top-Y=485px | x=left@40px | size=200×48
Language Selector | top-Y=495px | x=right@40px | size=120×32
RESET DATA (Destructive) | top-Y=565px | x=centered | size=280×56
BACK | top-Y=30px | x=left@20px | size=100×44
Version / Credits Text | top-Y=700px | x=centered | size=340×80
```

---

### Screen 10: HowToPlayScreen

**A) BACKGROUND IMAGE (ui/how_to_play.png | 480×854px):**

Tutorial overlay with step-by-step visual guides. Background: semi-transparent dark overlay (`#0D0D0D` at 85% opacity) covering full screen. Foreground: four vertical instructional card frames (340×150px each, 2px `#00D9FF` stroke, `#1A1A2E` fill) stacked at y=100px, y=270px, y=440px, y=610px, centered. Leave all card interiors blank (code renders step numbers, instructional text, and small animated diagrams). Top banner (360×50px, 2px `#FFD700` stroke, `#1A1A2E` fill) at y=40px—leave blank for "HOW TO PLAY" title. Decorative elements: small corner brackets (`#E63946`, 3px line weight) at top-left and bottom-right of each card (8×8px L-shapes, not filled). Bottom action area: 340×50px frame at y=780px, 2px `#E8E8E8` stroke, `#0D0D0D` fill—leave blank for button prompts. Subtle pulsing glow suggestion: soft 4px blur outer shadow on all cards (`#00D9FF` at 20% opacity).

**B) BUTTON LAYOUT (code-rendered):**

```
HOW TO PLAY Title | top-Y=50px | x=centered | size=300×40
[Step 1 Card Interior - Swipe Mechanics] | top-Y=110px | x=centered | size=340×130
[Step 2 Card Interior - Dodge Beams] | top-Y=280px | x=centered | size=340×130
[Step 3 Card Interior - Build Combos] | top-Y=450px | x=centered | size=340×130
[Step 4 Card Interior - Earn Scrolls] | top-Y=620px | x=centered | size=340×130
NEXT STEP / PREV STEP Navigation | top-Y=785px | x=left@40px, right@40px | size=80×40 each
CLOSE Tutorial | top-Y=30px | x=right@20px | size=50×50
SKIP Tutorial | top-Y=785px | x=centered | size=200×40
```

---

## 4. Export Checklist

```
- ui/main_menu.png (480×854)
- ui/dojo_select.png (480×854)
- ui/game_bamboo.png (480×854)
- ui/game_sanctum.png (480×854)
- ui/game_void.png (480×854)
- ui/game_over.png (480×854)
- ui/leaderboard.png (480×854)
- ui/shop.png (480×854)
- ui/settings.png (480×854)
- ui/how_to_play.png (480×854)
- icon_512.png (512×512)
```

**Total Files: 11**  
**All UI PNGs use `ui/` prefix. App icon is root-level `icon_512.png` only.**

---

**CRITICAL REMINDERS FOR AI GENERATION:**
1. **NO text, NO buttons, NO interactive labels in any generated image.**
2. **Frame outlines and decorative panels ONLY—all interiors left blank.**
3. **Exact hex colors from palette: `#0D0D0D`, `#1A1A2E`, `#00D9FF`, `#E63946`, `#FFD700`, `#6A0572`, `#E8E8E8`.**
4. **All screen PNGs are 480×854px portrait. App icon is 512×512px with solid background (no transparency).**
5. **Filename precision is mandatory. Use exact paths as listed in checklist.**
