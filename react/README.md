# ⚽ Premier League Top Trumps - React + Framer Motion Arena

A premium, highly responsive **React + Tailwind CSS** suite for displaying and playing Premier League Top Trumps, complete with:
- **Team colors dynamic rendering** (background gradients customized by the club's colors).
- **High-resolution CDN images** lookup for club badges and player portraits.
- **Dynamic holographic/shiny card sheen effect** with linear gradient animations mimicking authentic physical trading cards.
- **Robust Framer Motion Animations** for realistic physical dealer patterns (card dealing, 3D flip card reveals, and status banners).
- **Actual Accurate Cards Data** containing authentic player statistics.
- **Facedown Shield card** design imitating physical deck states.

---

## 🚀 Installation & Setup

1. Copy **`TopTrumpsCard.tsx`** and **`InteractiveArena.tsx`** into your React project (e.g., `src/components/`).
2. Install **Framer Motion** for premium interactive physics overlays:
   ```bash
   npm install framer-motion
   ```
3. Ensure you have **Tailwind CSS** set up in your React project. If you don't, you can install it following the official [Tailwind CSS guidelines](https://tailwindcss.com/docs/installation).
4. The components inject custom CSS `@keyframes` and perspective layers automatically, ensuring clean rendering with 3D Y-axis transitions.

---

## 🛠️ Usage Example

You can render the fully simulated **Interactive Game Arena** as easily as importing the component:

```tsx
import React from 'react';
import InteractiveArena from './components/InteractiveArena';

function App() {
  return (
    <div className="App">
      <InteractiveArena />
    </div>
  );
}

export default App;
```

---

## 🎛️ Component Props API (`TopTrumpsCard`)

| Property | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| **`player`** | `PlPlayer` | *Required* | Raw stats & Premier League PID portrait data object. |
| **`team`** | `PlTeam` | *Required* | Raw club badge & primary/secondary color definition. |
| **`isShiny`** | `boolean` | `false` | When enabled, overlay holographic metallic animation layer. |
| **`activeStat`** | `string \| null` | `null` | The selected stat to outline in the deck. Highlighted with custom shadows & vibrant neon borders. |
| **`isClickable`** | `boolean` | `true` | Allows user to click and hover individual stat items. |
| **`onStatSelect`** | `(statName: string, value: number) => void` | `undefined` | Callback invoked when a stat is clicked. |

---

## 🌐 How to Publish & Deploy Both Projects

You now have a complete, polished environment with a **Kotlin Android App** and a **React Web App**. Here is how to publish and share both of them!

### Option A: Hosting Your React App Online (Fast & Free)

Deploying a React frontend project takes less than 2 minutes.

#### ⚡ Deploying via Vercel (Recomended)
1. Initialize a Git repository for your React project:
   ```bash
   git init
   git add .
   git commit -m "feat: premier league top trumps arena"
   ```
2. Put the code on **GitHub** (create a new empty repository and follow-up with `git push`).
3. Log into [Vercel](https://vercel.com/) with your GitHub account.
4. Click **Add New Project**, select your repository, and click **Deploy**. Vercel will build and assign you a free, secure SSL `.vercel.app` URL automatically!

#### ⚡ Deploying via Netlify
1. Log into [Netlify](https://www.netlify.com/).
2. Drag and drop your project's build folder (`dist/` or `build/` generated after running `npm run build`) directly onto Netlify's web dashboard.
3. Your web applet is instantly online with a secure live link!

---

### Option B: Publishing Your Kotlin Android App

Your Android game uses a modern Jetpack Compose build system and is ready to turn into shared packages.

#### 📦 1. Exporting Your Android Project ZIP & Code
You can export this complete native project as a `.ZIP` file anytime directly from the AI Studio environment via the Editor Options menu (at the top right of the sidebar). This allows you to open and modify the code locally using **Android Studio**.

#### 🚀 2. Building Your Release APK
1. Open the project inside **Android Studio**.
2. Go to **Build** > **Generate Signed Bundle / APK...** in the top menu.
3. Select **APK** or **Android App Bundle (AAB)** (use AAB if you are planning to submit to Google Play Store).
4. Create a keystore if you do not have one to sign your production release securely (make sure to store the password keys safely).
5. Build the `release` flavor. Your signed APK will be output in `app/release/app-release.apk`, which you can share directly with friends or host online!

#### 🍀 3. Host APKs with GitHub Releases
1. Push your Android project code to a public/private GitHub repository.
2. Under "Releases" on the right sidebar, click **Create a new release**.
3. Fill in code tags (e.g. `v1.0.0`), put brief changelog descriptions, and **drag and drop your `app-release.apk`** binary directly into the assets box.
4. Hit **Publish Release**. Users can now download and install the app package directly onto their Android physical devices immediately!
