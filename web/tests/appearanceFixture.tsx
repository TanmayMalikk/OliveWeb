import { createRoot } from "react-dom/client";
import { AppearanceSettings, initializeAppearance } from "../src/components/AppearanceSettings";
import "../src/styles.css";
import { WalkthroughCoachmark } from "../src/users/shared/safe_app/WalkthroughCoachmark";

initializeAppearance();
createRoot(document.getElementById("root")!).render(
  <main className="safe-shell" style={{display: "block", padding: "2rem"}}>
    <h1>Appearance preview</h1>
    <aside className="safe-sidebar" style={{position: "relative", height: "auto", marginBottom: "1rem"}}>
      <nav id="safe-navigation"><div className="safe-nav-group">
        <p>Workspace</p>
        <button aria-current="page">Home</button>
        <button>Settings</button>
      </div></nav>
    </aside>
    <div className="settings-grid">
      <AppearanceSettings />
      <section className="panel">
        <h2>Account settings</h2>
        <p>Manage your profile and preferences.</p>
        <label className="field">Display name<input defaultValue="Preview" /></label>
        <button className="button">Save changes</button>
        <button className="button outline">Cancel</button>
        <button className="button" disabled>Unavailable action</button>
        <label className="field">Unavailable field<input disabled defaultValue="Saved value" /></label>
        <label className="field">Optional detail<input placeholder="Enter a detail" /></label>
      </section>
    </div>
    {location.search.includes("walkthrough") && <WalkthroughCoachmark role="USER" activeStepId="home_sidebar_nav"
      onAdvance={() => {}} onOpenContents={() => {}} onSkip={() => {}} />}
  </main>,
);
