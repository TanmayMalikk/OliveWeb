// Reminder to update pages manually here for the left sidebar.
const pages = [
  {
    section: "Start Here",
    title: "Overview & Abstract",
    slug: "overview",
    file: "./docs/1-start-here/1.1-overview.md",
  },
  {
    section: "Start Here",
    title: "Setup & Dependencies",
    slug: "getting-started",
    file: "./docs/1-start-here/1.2-getting-started.md",
  },
  {
    section: "Start Here",
    title: "Configuration & Deployment",
    slug: "configuration",
    file: "./docs/1-start-here/1.3-configuration.md",
  },
  {
    section: "Android App",
    title: "Features & Screenshots",
    slug: "features",
    file: "./docs/2-android-app/2.1-features.md",
  },
  {
    section: "Android App",
    title: "Architecture & Modules",
    slug: "project-structure",
    file: "./docs/2-android-app/2.2-project-structure.md",
  },
  {
    section: "Android App",
    title: "UML Diagrams",
    slug: "uml-diagrams",
    files: [
      "./docs/2-android-app/2.3-uml-diagrams/2.3.1-architecture-and-core-classes.md",
      "./docs/2-android-app/2.3-uml-diagrams/2.3.2-feature-class-diagrams.md",
      "./docs/2-android-app/2.3-uml-diagrams/2.3.3-sequence-state-user-flow.md",
    ],
  },
  {
    section: "Android App",
    title: "Android Classes & Functions",
    slug: "android-api",
    type: "dokka",
    file: "./docs/2-android-app/2.4-android-api.md",
  },
  {
    section: "Web Portal",
    title: "Web Portal Guide & Diagrams",
    slug: "web-portal",
    file: "./docs/3-web-portal/3.1-web-portal.md",
  },
  {
    section: "Web Portal",
    title: "Web Classes & Functions",
    slug: "web-api",
    type: "dokka",
    file: "./docs/3-web-portal/3.2-web-api.md",
  },
  {
    section: "On-Device OCR",
    title: "On-Device OCR Guide & Diagrams",
    slug: "ocr",
    file: "./docs/4-on-device-ocr/4.1-ocr.md",
  },
  {
    section: "On-Device OCR",
    title: "OCR Classes & Functions",
    slug: "ocr-api",
    type: "dokka",
    file: "./docs/4-on-device-ocr/4.2-ocr-api.md",
  },
  {
    section: "Wear OS",
    title: "Wear OS Guide & Diagrams",
    slug: "wear-os",
    file: "./docs/5-wear-os/5.1-wear-os.md",
  },
  {
    section: "Wear OS",
    title: "Wear OS Classes & Functions",
    slug: "wear-api",
    type: "dokka",
    file: "./docs/5-wear-os/5.2-wear-api.md",
  },
  {
    section: "Backend & Data",
    title: "Database Schema & ERD",
    slug: "database-erd",
    file: "./docs/6-backend-data/6.1-database-erd.md",
  },
  {
    section: "Backend & Data",
    title: "VoIP Architecture",
    slug: "voip",
    file: "./docs/6-backend-data/6.2-Voip.md",
  },
  {
    section: "Backend & Data",
    title: "Backend & VoIP Classes & Functions",
    slug: "backend-api",
    type: "dokka",
    file: "./docs/6-backend-data/6.3-backend-api.md",
  },
  {
    section: "Quality Assurance",
    title: "Testing & Code Coverage",
    slug: "testing",
    file: "./docs/7-quality-assurance/7.1-testing.md",
  },
  {
    section: "Quality Assurance",
    title: "Bug Tracking Reports",
    slug: "bug-reports",
    file: "./docs/7-quality-assurance/7.2-bug-reports.md",
  },
  {
    section: "Contributions",
    title: "Work Log",
    slug: "work-log",
    file: "./docs/8-contributions/8.1-work-log.md",
  },
];

let sectionCounter = 0;
let subCounter = 0;
let lastSection = "";
for (const page of pages) {
  if (page.section !== lastSection) {
    sectionCounter += 1;
    subCounter = 1;
    lastSection = page.section;
  } else {
    subCounter += 1;
  }
  page.sectionNumber = sectionCounter;
  page.number = `${sectionCounter}.${subCounter}`;
}

const article = document.querySelector("#article");
const primaryNav = document.querySelector("#primary-nav");
const tableOfContents = document.querySelector("#table-of-contents");
const breadcrumbs = document.querySelector("#breadcrumbs");
const pagination = document.querySelector("#page-pagination");
const menuToggle = document.querySelector(".menu-toggle");
const backdrop = document.querySelector(".sidebar-backdrop");
const sidebar = document.querySelector("#sidebar");

const SIDEBAR_STORAGE_KEY = "olive-devguide-sidebar-collapsed";
const mobileMedia = window.matchMedia("(max-width: 680px)");

let mermaidInitialized = false;
let loadedSlug = null;
let tocObserver = null;
let currentRenderToken = 0;

if ("scrollRestoration" in history) {
  history.scrollRestoration = "manual";
}

function scrollPageToTop() {
  window.scrollTo(0, 0);
  document.documentElement.scrollTop = 0;
  document.body.scrollTop = 0;
}

function renderNavigation(activeSlug) {
  let currentSection = "";
  primaryNav.innerHTML = pages
    .map((page) => {
      const sectionLabel =
        page.section !== currentSection
          ? `<p class="nav-section">${page.sectionNumber}. ${page.section}</p>`
          : "";
      currentSection = page.section;
      const active = page.slug === activeSlug;

      return `${sectionLabel}<a class="nav-link${active ? " active" : ""}" href="#/${page.slug}"${
        active ? ' aria-current="page"' : ""
      }><span class="nav-num">${page.number}</span><span class="nav-text">${page.title}</span></a>`;
    })
    .join("");
}

function slugify(text) {
  return (
    text
      .toLowerCase()
      .trim()
      .replace(/[^\w -]/g, "")
      .replace(/\s+/g, "-") || "section"
  );
}

function stripManualHeadingNumbers(container) {
  for (const heading of container.querySelectorAll("h2, h3")) {
    const first = heading.firstChild;
    if (first && first.nodeType === Node.TEXT_NODE) {
      first.nodeValue = first.nodeValue.replace(/^\s*\d+(?:\.\d+)*\.?\s+/, "");
    }
  }
}

function assignHeadingIds(container) {
  const seen = new Map();
  for (const heading of container.querySelectorAll("h1, h2, h3, h4")) {
    const base = slugify(heading.textContent);
    const count = (seen.get(base) || 0) + 1;
    seen.set(base, count);
    heading.id = count === 1 ? base : `${base}-${count}`;
  }
}

function applyHeadingNumbers(container, pageNumber) {
  let h1Done = false;
  let h2Count = 0;
  let h3Count = 0;

  for (const heading of container.querySelectorAll("h1, h2, h3")) {
    let num = "";
    if (heading.tagName === "H1") {
      if (h1Done) continue;
      h1Done = true;
      num = pageNumber;
    } else if (heading.tagName === "H2") {
      h2Count += 1;
      h3Count = 0;
      num = `${pageNumber}.${h2Count}`;
    } else if (heading.tagName === "H3") {
      h3Count += 1;
      num = h2Count > 0 ? `${pageNumber}.${h2Count}.${h3Count}` : `${pageNumber}.${h3Count}`;
    }

    heading.dataset.sectionNumber = num;
    heading.dataset.cleanTitle = heading.textContent.trim();

    const numSpan = document.createElement("span");
    numSpan.className = "heading-num";
    numSpan.textContent = num;
    heading.prepend(numSpan, " ");
  }
}

function wrapTables(container) {
  for (const table of container.querySelectorAll("table")) {
    if (table.parentElement?.classList.contains("table-wrap")) continue;
    const wrapper = document.createElement("div");
    wrapper.className = "table-wrap";
    table.parentNode.insertBefore(wrapper, table);
    wrapper.appendChild(table);
  }
}

function insertPathBreakHints(container) {
  for (const codeEl of container.querySelectorAll(":not(pre) > code")) {
    if (codeEl.children.length === 0) {
      codeEl.innerHTML = formatCodeTokens(codeEl.textContent);
    }
  }
  for (const linkEl of container.querySelectorAll("a")) {
    if (linkEl.children.length === 0 && /[./,]/.test(linkEl.textContent || "")) {
      linkEl.innerHTML = formatCodeTokens(linkEl.textContent);
    }
  }
}

function setActiveTocLink(headingId) {
  if (!headingId) return;
  let activeLink = null;
  for (const link of tableOfContents.querySelectorAll(".toc-link")) {
    const matches = link.dataset.headingId === headingId;
    link.classList.toggle("active", matches);
    if (matches) activeLink = link;
  }
  if (activeLink && tableOfContents.clientHeight > 0) {
    const linkTop = activeLink.offsetTop;
    const linkBottom = linkTop + activeLink.offsetHeight;
    const viewTop = tableOfContents.scrollTop;
    const viewBottom = viewTop + tableOfContents.clientHeight;
    if (linkTop < viewTop) {
      tableOfContents.scrollTop = linkTop;
    } else if (linkBottom > viewBottom) {
      tableOfContents.scrollTop = linkBottom - tableOfContents.clientHeight;
    }
  }
}

function scrollToHeading(headingId) {
  if (!headingId) return;
  const target = article.querySelector(`#${CSS.escape(headingId)}`);
  if (target) {
    target.scrollIntoView({ behavior: "smooth", block: "start" });
    setActiveTocLink(headingId);
  }
}

function renderTableOfContents(pageSlug, headingSelector = "h2, h3") {
  const headings = article.querySelectorAll(headingSelector);
  tableOfContents.innerHTML = "";

  for (const heading of headings) {
    const link = document.createElement("a");
    link.href = `#/${pageSlug}#${heading.id}`;
    link.dataset.headingId = heading.id;
    const num = heading.dataset.sectionNumber || "";
    const label = heading.dataset.cleanTitle || heading.textContent.trim();
    link.innerHTML = `${num ? `<span class="toc-num">${escapeHtml(num)}</span>` : ""}<span class="toc-text">${formatCodeTokens(label)}</span>`;
    link.className = heading.tagName === "H3" ? "toc-link toc-link-nested" : "toc-link";
    tableOfContents.append(link);
  }
  tableOfContents.scrollTop = 0;
}

function disconnectTocObserver() {
  if (tocObserver) {
    tocObserver.disconnect();
    tocObserver = null;
  }
}

function setupTocScrollSpy(headingSelector = "h2[id], h3[id]") {
  disconnectTocObserver();
  const headings = Array.from(article.querySelectorAll(headingSelector));
  if (!headings.length) return;

  setActiveTocLink(headings[0].id);

  if (!("IntersectionObserver" in window)) return;
  tocObserver = new IntersectionObserver(
    (entries) => {
      const visible = entries
        .filter((entry) => entry.isIntersecting)
        .sort((a, b) => a.boundingClientRect.top - b.boundingClientRect.top);
      if (visible.length) {
        setActiveTocLink(visible[0].target.id);
      }
    },
    {
      rootMargin: "-80px 0px -70% 0px",
      threshold: 0,
    },
  );

  for (const heading of headings) {
    tocObserver.observe(heading);
  }
}

function renderPagination(pageIndex) {
  const previous = pages[pageIndex - 1];
  const next = pages[pageIndex + 1];

  pagination.innerHTML = `
    ${
      previous
        ? `<a class="pagination-link previous" href="#/${previous.slug}">
            <span class="pagination-direction">← Previous</span>
            <span class="pagination-title">${previous.number} ${previous.title}</span>
          </a>`
        : "<span></span>"
    }
    ${
      next
        ? `<a class="pagination-link next" href="#/${next.slug}">
            <span class="pagination-direction">Next →</span>
            <span class="pagination-title">${next.number} ${next.title}</span>
          </a>`
        : "<span></span>"
    }`;
}

function syncSidebarToggleState() {
  if (mobileMedia.matches) {
    const isOpen = document.body.classList.contains("sidebar-open");
    menuToggle.setAttribute("aria-expanded", String(isOpen));
    menuToggle.setAttribute(
      "aria-label",
      isOpen ? "Close documentation navigation" : "Open documentation navigation",
    );
    menuToggle.title = isOpen ? "Close menu" : "Open menu";
  } else {
    const isExpanded = !document.body.classList.contains("sidebar-collapsed");
    menuToggle.setAttribute("aria-expanded", String(isExpanded));
    menuToggle.setAttribute(
      "aria-label",
      isExpanded ? "Collapse sidebar" : "Expand sidebar",
    );
    menuToggle.title = isExpanded ? "Collapse sidebar" : "Expand sidebar";
  }
}

function setSidebarCollapsed(isCollapsed) {
  document.body.classList.toggle("sidebar-collapsed", isCollapsed);
  try {
    localStorage.setItem(SIDEBAR_STORAGE_KEY, isCollapsed ? "1" : "0");
  } catch {
    // Ignore storage failures in restricted browsing contexts.
  }
  syncSidebarToggleState();
}

function setSidebarOpen(isOpen) {
  document.body.classList.toggle("sidebar-open", isOpen);
  syncSidebarToggleState();
}

async function renderMermaidDiagrams() {
  const codeBlocks = article.querySelectorAll("pre > code.language-mermaid");
  if (!codeBlocks.length) return;
  if (!window.mermaid) {
    throw new Error("The Mermaid renderer did not load. Check your internet connection.");
  }

  if (!mermaidInitialized) {
    let layoutMode = "dagre";
    try {
      if (typeof window.mermaid.registerLayoutLoaders === "function") {
        const elkMod = await import(
          "https://cdn.jsdelivr.net/npm/@mermaid-js/layout-elk@0.1.7/dist/mermaid-layout-elk.esm.min.mjs"
        );
        const elkLayouts = elkMod.default || elkMod;
        if (elkLayouts) {
          window.mermaid.registerLayoutLoaders(elkLayouts);
          layoutMode = "elk";
        }
      }
    } catch {
      layoutMode = "dagre";
    }

    window.mermaid.initialize({
      startOnLoad: false,
      layout: layoutMode,
      elk: {
        mergeEdges: true,
        nodePlacementStrategy: "NETWORK_SIMPLEX",
      },
      flowchart: {
        curve: "linear",
        nodeSpacing: 44,
        rankSpacing: 52,
        padding: 12,
      },
      class: {
        hideEmptyMembersBox: true,
      },
      state: {
        padding: 10,
      },
      sequence: {
        actorMargin: 45,
        messageMargin: 32,
      },
      theme: "base",
      themeVariables: {
        fontFamily: '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif',
        fontSize: "13px",
        primaryColor: "#eff4ec",
        primaryTextColor: "#1f2328",
        primaryBorderColor: "#354e2c",
        lineColor: "#59636e",
        secondaryColor: "#f6f8fa",
        tertiaryColor: "#ffffff",
        clusterBkg: "#f6f8fa",
        clusterBorder: "#d0d7de",
        edgeLabelBackground: "#ffffff",
        actorBkg: "#eff4ec",
        actorBorder: "#354e2c",
        actorTextColor: "#1f2328",
        signalColor: "#1f2328",
        signalTextColor: "#1f2328",
        labelBoxBkgColor: "#f6f8fa",
        labelBoxBorderColor: "#d0d7de",
        noteBkgColor: "#faf9f5",
        noteBorderColor: "#d0d7de",
      },
    });
    mermaidInitialized = true;
  }

  const diagrams = Array.from(codeBlocks, (code) => {
    const diagram = document.createElement("div");
    diagram.className = "mermaid";
    diagram.textContent = code.textContent;
    code.parentElement.replaceWith(diagram);
    return diagram;
  });

  await window.mermaid.run({ nodes: diagrams });

  for (const diagram of diagrams) {
    const svg = diagram.querySelector("svg");
    if (!svg) continue;
    try {
      const box = svg.getBBox();
      if (box.width > 0 && box.height > 0) {
        const vb = svg.viewBox?.baseVal;
        const curX = vb && vb.width ? vb.x : box.x;
        const curY = vb && vb.height ? vb.y : box.y;
        const curW = vb && vb.width ? vb.width : box.width;
        const curH = vb && vb.height ? vb.height : box.height;
        const pad = 16;
        const minX = Math.min(curX, box.x) - pad;
        const minY = Math.min(curY, box.y) - pad;
        const maxX = Math.max(curX + curW, box.x + box.width) + pad;
        const maxY = Math.max(curY + curH, box.y + box.height) + pad;
        svg.setAttribute("viewBox", `${minX} ${minY} ${maxX - minX} ${maxY - minY}`);
      }
    } catch {
      // Ignore hidden SVGs without bounding boxes.
    }
  }
}

let diagramModal = null;

function ensureDiagramModal() {
  if (diagramModal) return diagramModal;

  const overlay = document.createElement("div");
  overlay.id = "diagram-modal";
  overlay.className = "diagram-modal";
  overlay.hidden = true;
  overlay.setAttribute("role", "dialog");
  overlay.setAttribute("aria-modal", "true");
  overlay.setAttribute("aria-label", "Full screen diagram viewer");
  overlay.innerHTML = `
    <div class="diagram-modal-bar">
      <span class="diagram-modal-title"></span>
      <div class="diagram-modal-controls">
        <button type="button" class="diagram-ctrl-btn" data-action="out" aria-label="Zoom out">-</button>
        <span class="diagram-zoom-level">100%</span>
        <button type="button" class="diagram-ctrl-btn" data-action="in" aria-label="Zoom in">+</button>
        <button type="button" class="diagram-ctrl-btn" data-action="reset">Reset</button>
        <button type="button" class="diagram-ctrl-btn diagram-ctrl-close" data-action="close">Close</button>
      </div>
    </div>
    <div class="diagram-modal-stage">
      <div class="diagram-modal-canvas"></div>
    </div>`;
  document.body.append(overlay);

  const titleEl = overlay.querySelector(".diagram-modal-title");
  const zoomLabel = overlay.querySelector(".diagram-zoom-level");
  const stage = overlay.querySelector(".diagram-modal-stage");
  const canvas = overlay.querySelector(".diagram-modal-canvas");

  const state = { scale: 1, tx: 0, ty: 0, dragging: false, startX: 0, startY: 0 };

  function applyTransform() {
    canvas.style.transform = `translate(${state.tx}px, ${state.ty}px) scale(${state.scale})`;
    zoomLabel.textContent = `${Math.round(state.scale * 100)}%`;
  }

  function closeModal() {
    overlay.hidden = true;
    document.body.classList.remove("modal-open");
    canvas.innerHTML = "";
  }

  overlay.addEventListener("click", (event) => {
    const btn = event.target.closest("[data-action]");
    if (!btn) return;
    const action = btn.dataset.action;
    if (action === "in") {
      state.scale = Math.min(4, Number((state.scale + 0.25).toFixed(2)));
      applyTransform();
    } else if (action === "out") {
      state.scale = Math.max(0.25, Number((state.scale - 0.25).toFixed(2)));
      applyTransform();
    } else if (action === "reset") {
      state.scale = 1;
      state.tx = 0;
      state.ty = 0;
      applyTransform();
    } else if (action === "close") {
      closeModal();
    }
  });

  stage.addEventListener(
    "wheel",
    (event) => {
      event.preventDefault();
      const delta = event.deltaY < 0 ? 0.15 : -0.15;
      state.scale = Math.min(4, Math.max(0.25, Number((state.scale + delta).toFixed(2))));
      applyTransform();
    },
    { passive: false },
  );

  stage.addEventListener("pointerdown", (event) => {
    state.dragging = true;
    state.startX = event.clientX - state.tx;
    state.startY = event.clientY - state.ty;
    stage.classList.add("dragging");
    stage.setPointerCapture(event.pointerId);
  });

  stage.addEventListener("pointermove", (event) => {
    if (!state.dragging) return;
    state.tx = event.clientX - state.startX;
    state.ty = event.clientY - state.startY;
    applyTransform();
  });

  const endDrag = (event) => {
    if (!state.dragging) return;
    state.dragging = false;
    stage.classList.remove("dragging");
    if (stage.hasPointerCapture?.(event.pointerId)) {
      stage.releasePointerCapture(event.pointerId);
    }
  };
  stage.addEventListener("pointerup", endDrag);
  stage.addEventListener("pointercancel", endDrag);

  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && !overlay.hidden) {
      closeModal();
    }
  });

  diagramModal = {
    open(svgEl, title) {
      titleEl.textContent = title || "Diagram";
      overlay.hidden = false;
      document.body.classList.add("modal-open");
      const clone = svgEl.cloneNode(true);
      const vb = svgEl.viewBox?.baseVal;
      const natW = vb && vb.width ? vb.width : svgEl.getBoundingClientRect().width || 800;
      const natH = vb && vb.height ? vb.height : svgEl.getBoundingClientRect().height || 600;
      const availW = Math.max(320, stage.clientWidth - 48);
      const availH = Math.max(240, stage.clientHeight - 48);
      const fitRatio = Math.min(availW / natW, availH / natH);
      clone.removeAttribute("width");
      clone.removeAttribute("height");
      clone.style.width = `${Math.round(natW * fitRatio)}px`;
      clone.style.height = `${Math.round(natH * fitRatio)}px`;
      clone.style.maxWidth = "none";
      canvas.innerHTML = "";
      canvas.append(clone);
      state.scale = 1;
      state.tx = 0;
      state.ty = 0;
      applyTransform();
    },
  };
  return diagramModal;
}

function attachDiagramZoomControls() {
  const modal = ensureDiagramModal();
  let lastHeading = document.title.split(" | ")[0];

  for (const node of article.querySelectorAll("h1, h2, h3, h4, .mermaid")) {
    if (node.classList.contains("mermaid")) {
      const svg = node.querySelector("svg");
      if (!svg || node.parentElement?.classList.contains("diagram-frame")) continue;

      const frame = document.createElement("div");
      frame.className = "diagram-frame";

      const toolbar = document.createElement("div");
      toolbar.className = "diagram-toolbar";

      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "diagram-zoom-btn";
      btn.textContent = "Full screen";

      const titleForDiagram = lastHeading;
      const openHere = () => {
        const liveSvg = node.querySelector("svg");
        if (liveSvg) modal.open(liveSvg, titleForDiagram);
      };

      btn.addEventListener("click", openHere);
      node.addEventListener("click", openHere);

      toolbar.append(btn);
      node.parentNode.insertBefore(frame, node);
      frame.append(toolbar, node);
    } else if (node.dataset.sectionNumber && node.dataset.cleanTitle) {
      lastHeading = `${node.dataset.sectionNumber} ${node.dataset.cleanTitle}`;
    } else {
      lastHeading = (node.textContent || "").trim();
    }
  }
}

function escapeHtml(value) {
  return String(value)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function formatCodeTokens(value) {
  return escapeHtml(value).replace(/([./,]|&lt;)/g, "$1<wbr>");
}

// Renders the merged Dokka Markdown page of one module.
function renderDokkaPage(markdown) {
  if (!window.marked) {
    throw new Error("The Markdown renderer did not load. Check your internet connection.");
  }
  article.innerHTML = window.marked.parse(markdown);
  article.querySelectorAll("a[href]").forEach((link) => {
    if (/^https?:/i.test(link.getAttribute("href"))) {
      link.target = "_blank";
      link.rel = "noopener noreferrer";
    }
  });
  formatDokkaSignatures(article);
  decorateApiEntries(article);
  wrapTables(article);
  insertPathBreakHints(article);
}

// Splits text on top-level commas or "=" so generics, lambdas and default values stay together.
function splitTopLevel(text, separator) {
  const parts = [];
  let depth = 0;
  let current = "";
  for (let i = 0; i < text.length; i += 1) {
    const ch = text[i];
    if ((ch === "-" || ch === "=") && text[i + 1] === ">") {
      current += ch + ">";
      i += 1;
      continue;
    }
    if ("(<[{".includes(ch)) depth += 1;
    if (")>]}".includes(ch)) depth -= 1;
    if (ch === separator && depth === 0) {
      parts.push(current);
      current = "";
    } else {
      current += ch;
    }
  }
  parts.push(current);
  return parts;
}

// Reads parameter names, types, defaults and the return type out of a Kotlin or JavaScript signature.
function parseSignature(signature) {
  const text = signature.replace(/\s+/g, " ").trim();
  const open = text.indexOf("(");
  const result = { params: [], returnType: "" };
  if (open === -1) {
    const property = text.match(/\b(?:val|var)\s+[^:]+:\s*(.+)$/);
    if (property) result.returnType = property[1].trim();
    return result;
  }
  let depth = 0;
  let close = -1;
  for (let i = open; i < text.length; i += 1) {
    if ((text[i] === "-" || text[i] === "=") && text[i + 1] === ">") {
      i += 1;
      continue;
    }
    if ("(<[{".includes(text[i])) depth += 1;
    if (")>]}".includes(text[i])) depth -= 1;
    if (depth === 0) {
      close = i;
      break;
    }
  }
  if (close === -1) return result;
  const inner = text.slice(open + 1, close).trim();
  if (inner) {
    for (const piece of splitTopLevel(inner, ",")) {
      const colon = splitTopLevel(piece, ":");
      if (colon.length < 2) {
        const bare = piece.trim().replace(/^(?:\.\.\.|vararg\s+)/, "");
        if (bare) result.params.push({ name: bare.split("=")[0].trim(), type: "", defaultValue: (bare.split("=")[1] || "").trim() });
        continue;
      }
      const name = colon[0]
        .replace(/@\w+(\([^)]*\))?\s*/g, "")
        .replace(/^(?:vararg|val|var|noinline|crossinline)\s+/, "")
        .trim();
      const equals = splitTopLevel(colon.slice(1).join(":"), "=");
      result.params.push({ name, type: equals[0].trim(), defaultValue: equals.slice(1).join("=").trim() });
    }
  }
  const tail = text.slice(close + 1).match(/^\s*:\s*(.+)$/);
  if (tail) result.returnType = tail[1].trim();
  return result;
}

const apiModifiers = new Set(["suspend", "override", "abstract", "open", "operator", "inline", "infix", "async", "static", "private", "internal", "protected", "sealed", "data", "enum", "annotation", "value", "const", "lateinit"]);
const apiKinds = { fun: "function", function: "function", val: "property", var: "property", class: "class", interface: "interface", object: "object", constructor: "constructor", typealias: "typealias" };

function labelOfParagraph(node) {
  const only = node.tagName === "P" && node.children.length === 1 && node.firstElementChild.tagName === "STRONG";
  return only && node.textContent.trim() === node.firstElementChild.textContent.trim() ? node.textContent.trim() : "";
}

function buildParamsTable(table, parsed) {
  const lookup = new Map(parsed.params.map((param) => [param.name, param]));
  const entries = [...table.querySelectorAll("tr")]
    .filter((row) => row.querySelector("td"))
    .map((row) => {
      const cells = [...row.children];
      const name = cells[0].textContent.trim();
      const known = lookup.get(name) || {};
      let type = known.type || "";
      let descriptionHtml = cells[1]?.innerHTML || "";
      const lead = cells[1]?.firstElementChild;
      if (!type && lead && lead.tagName === "CODE" && cells[1].firstChild === lead) {
        type = lead.textContent;
        descriptionHtml = descriptionHtml.slice(lead.outerHTML.length).trim();
      }
      return { name, type, defaultValue: known.defaultValue || "", descriptionHtml };
    });
  const described = entries.some((entry) => entry.descriptionHtml.trim());
  const rows = entries
    .map((entry) => {
      const pill = entry.defaultValue ? `<span class="api-default-pill">default <code>${formatCodeTokens(entry.defaultValue)}</code></span>` : "";
      const type = entry.type ? `<code>${formatCodeTokens(entry.type)}</code>` : "";
      return `<tr><td><code>${formatCodeTokens(entry.name)}</code>${pill}</td><td>${type}</td>${described ? `<td>${entry.descriptionHtml}</td>` : ""}</tr>`;
    })
    .join("");
  const wrap = document.createElement("div");
  wrap.className = "table-wrap";
  wrap.innerHTML = `<table class="api-params-table${described ? "" : " compact"}"><thead><tr><th>Parameter</th><th>Type</th>${described ? "<th>Description</th>" : ""}</tr></thead><tbody>${rows}</tbody></table>`;
  return wrap;
}

// Turns Dokka-style member sections into the entry cards the guide's API pages have always used.
function decorateApiEntries(container) {
  for (const heading of [...container.querySelectorAll("h4, h5, h6")]) {
    const body = [];
    for (let node = heading.nextElementSibling; node && !/^H[1-6]$/.test(node.tagName); node = node.nextElementSibling) body.push(node);

    const signatureNode = body.find((node) => node.classList.contains("dokka-signature"));
    const signature = signatureNode ? signatureNode.textContent : "";
    const parsed = parseSignature(signature);
    const returns = parsed.returnType;
    const tags = [];
    let kind = "";
    for (const word of signature.replace(/\(.*$/, "").trim().split(/\s+/)) {
      if (apiKinds[word] && !kind) kind = apiKinds[word];
      else if (apiModifiers.has(word)) tags.push(word);
    }
    if (kind) tags.unshift(kind);
    const isType = ["class", "interface", "object", "typealias"].includes(kind);

    const card = document.createElement("article");
    card.className = "api-entry";
    const header = document.createElement("div");
    header.className = "api-entry-header";
    const returnSuffix = !isType && returns && returns !== "Unit" ? `<span class="api-entry-ret">returns <code>${formatCodeTokens(returns)}</code></span>` : "";
    const name = heading.textContent.trim();
    heading.classList.add("api-entry-title");
    heading.innerHTML = `<code>${formatCodeTokens(name)}</code>${returnSuffix}`;
    const tagBox = document.createElement("div");
    tagBox.className = "api-tags";
    tagBox.innerHTML = tags.map((tag) => `<span class="api-tag">${escapeHtml(tag)}</span>`).join("");
    heading.parentNode.insertBefore(card, heading);
    header.append(heading, tagBox);
    card.append(header);

    let descriptionDone = false;
    let returnLine = null;
    for (let i = 0; i < body.length; i += 1) {
      const node = body[i];
      if (node === signatureNode) {
        if (isType) {
          node.className = "api-file-meta api-entry-sig";
          card.append(node);
        } else {
          node.remove();
        }
        continue;
      }
      if (node.tagName === "P" && /^(@\w+\s*)+$/.test(node.textContent.trim())) {
        for (const annotation of node.textContent.trim().split(/\s+/)) {
          const tag = document.createElement("span");
          tag.className = "api-tag";
          tag.textContent = annotation;
          tagBox.append(tag);
        }
        node.remove();
        continue;
      }
      const label = labelOfParagraph(node);
      if (label === "Parameters" && body[i + 1]?.tagName === "TABLE") {
        const sub = document.createElement("h5");
        sub.className = "api-subheading";
        sub.textContent = "Parameters";
        card.append(sub, buildParamsTable(body[i + 1], parsed));
        body[i + 1].remove();
        node.remove();
        i += 1;
        continue;
      }
      if (label === "Return" || label === "Returns") {
        const text = body[i + 1];
        const line = document.createElement("p");
        line.className = "api-returns-line";
        const typeHtml = returns ? ` <code>${formatCodeTokens(returns)}</code>.` : "";
        line.innerHTML = `<strong>Returns</strong>${typeHtml} ${text && text.tagName === "P" ? text.innerHTML : ""}`;
        returnLine = line;
        if (text && text.tagName === "P") {
          text.remove();
          i += 1;
        }
        node.remove();
        continue;
      }
      if (!descriptionDone && node.tagName === "P" && !label) {
        node.classList.add("api-desc");
        descriptionDone = true;
      }
      card.append(node);
    }
    if (returnLine) card.append(returnLine);
  }

  // Group each file or class with its entries, like the sections of the older API pages.
  for (const heading of [...container.querySelectorAll("h3")]) {
    const section = document.createElement("section");
    section.className = "api-file";
    heading.parentNode.insertBefore(section, heading);
    heading.classList.add("api-file-heading");
    heading.innerHTML = `<code>${escapeHtml(heading.textContent.trim())}</code>`;
    section.append(heading);
    const entries = document.createElement("div");
    entries.className = "api-file-body";
    while (section.nextElementSibling && !/^H[1-3]$/.test(section.nextElementSibling.tagName) && !section.nextElementSibling.classList.contains("api-file")) {
      const next = section.nextElementSibling;
      if (next.classList.contains("api-entry")) {
        entries.append(next);
      } else if (!entries.children.length) {
        if (next.classList.contains("dokka-signature")) next.className = "api-file-meta";
        else if (next.tagName === "P") next.className = "api-file-summary-text";
        section.append(next);
      } else {
        entries.append(next);
      }
    }
    section.append(entries);
  }
}

// Gives Dokka's plain signature text a code look: the lead line of a page and the first line of each table cell.
function formatDokkaSignatures(container) {
  const keyword = /^(?:(?:public|private|internal|protected|open|abstract|final|sealed|data|enum|inline|value|annotation|suspend|override|operator|infix|const|lateinit|companion|fun|val|var|class|object|interface|typealias|constructor)\b)/;
  container.querySelectorAll(":scope > p").forEach((paragraph) => {
    if (keyword.test(paragraph.textContent.trim())) paragraph.classList.add("dokka-signature");
  });
  container.querySelectorAll("td").forEach((cell) => {
    const breakAt = cell.querySelector("br");
    if (!breakAt) return;
    const signature = document.createElement("div");
    signature.className = "dokka-sig";
    while (cell.firstChild && cell.firstChild !== breakAt) signature.appendChild(cell.firstChild);
    breakAt.remove();
    const description = document.createElement("div");
    description.className = "dokka-desc";
    while (cell.firstChild) description.appendChild(cell.firstChild);
    cell.append(signature);
    if (description.textContent.trim()) cell.append(description);
  });
  container.querySelectorAll("thead").forEach((head) => {
    if (!head.textContent.trim()) head.remove();
  });
  container.querySelectorAll("tbody td:first-child").forEach((cell) => cell.classList.add("dokka-name"));
}

async function renderPage() {
  const renderToken = ++currentRenderToken;
  const [slug, headingId] = window.location.hash.replace(/^#\/?/, "").split("#");
  const currentSlug = slug || "overview";

  const pageIndex = pages.findIndex((page) => page.slug === currentSlug);
  const page = pages[pageIndex];

  if (!page) {
    window.location.hash = "#/overview";
    return;
  }

  if (currentSlug === loadedSlug) {
    if (headingId) {
      scrollToHeading(headingId);
    } else {
      scrollPageToTop();
    }
    setSidebarOpen(false);
    return;
  }

  if (document.activeElement && pagination.contains(document.activeElement)) {
    document.activeElement.blur();
  }

  loadedSlug = null;
  disconnectTocObserver();
  renderNavigation(page.slug);
  breadcrumbs.innerHTML = `<span>Docs</span><span aria-hidden="true">/</span><span>${page.sectionNumber}. ${page.section}</span><span aria-hidden="true">/</span><strong>${page.number} ${page.title}</strong>`;
  document.title = `${page.title} | Olive Branch Developer Guide`;
  article.innerHTML = '<p class="loading-message">Loading documentation...</p>';
  tableOfContents.innerHTML = "";
  pagination.innerHTML = "";
  if (!headingId) {
    scrollPageToTop();
  }

  try {
    const isDokkaPage = page.type === "dokka";
    const sources = page.files || [page.file];
    const responses = await Promise.all(sources.map((src) => fetch(src)));
    if (renderToken !== currentRenderToken) return;
    const failed = responses.find((r) => !r.ok);
    if (failed) {
      throw new Error(`Could not load ${failed.url}: ${failed.status} ${failed.statusText}`);
    }
    const response = responses[0];
    if (isDokkaPage) {
      const markdown = await response.text();
      if (renderToken !== currentRenderToken) return;
      renderDokkaPage(markdown);
    } else {
      if (!window.marked) {
        throw new Error("The Markdown renderer did not load. Check your internet connection.");
      }
      const markdown = (await Promise.all(responses.map((r) => r.text()))).join("\n\n");
      if (renderToken !== currentRenderToken) return;
      article.innerHTML = window.marked.parse(markdown);
      wrapTables(article);
      insertPathBreakHints(article);
      await renderMermaidDiagrams();
      if (renderToken !== currentRenderToken) return;
    }

    if (!isDokkaPage) stripManualHeadingNumbers(article);
    assignHeadingIds(article);
    if (!isDokkaPage) applyHeadingNumbers(article, page.number);
    attachDiagramZoomControls();

    loadedSlug = page.slug;
    renderTableOfContents(page.slug, isDokkaPage ? "h2" : "h2, h3");
    renderPagination(pageIndex);

    if (headingId) {
      scrollToHeading(headingId);
      setupTocScrollSpy("h2[id], h3[id]");
    } else {
      scrollPageToTop();
      setupTocScrollSpy("h2[id], h3[id]");
      const h1 = article.querySelector("h1");
      if (h1) {
        h1.setAttribute("tabindex", "-1");
        h1.focus({ preventScroll: true });
      }
      requestAnimationFrame(() => {
        if (renderToken === currentRenderToken) scrollPageToTop();
      });
    }
  } catch (error) {
    if (renderToken !== currentRenderToken) return;
    loadedSlug = null;
    console.error(error);
    article.innerHTML = `
      <div class="error-message">
        <h1>Page unavailable</h1>
        <p>${escapeHtml(error.message)}</p>
        <p>Run this site through a local web server so the Markdown files can be loaded.</p>
      </div>`;
    pagination.innerHTML = "";
  }

  setSidebarOpen(false);
}

try {
  if (localStorage.getItem(SIDEBAR_STORAGE_KEY) === "1") {
    document.body.classList.add("sidebar-collapsed");
  }
} catch {
  // Ignore storage failures in restricted browsing contexts.
}
syncSidebarToggleState();

menuToggle.addEventListener("click", () => {
  if (mobileMedia.matches) {
    setSidebarOpen(!document.body.classList.contains("sidebar-open"));
  } else {
    setSidebarCollapsed(!document.body.classList.contains("sidebar-collapsed"));
  }
});
mobileMedia.addEventListener("change", syncSidebarToggleState);
backdrop.addEventListener("click", () => setSidebarOpen(false));
sidebar.addEventListener("click", (event) => {
  const link = event.target.closest("a");
  if (!link) return;
  if (link.getAttribute("href") === window.location.hash) {
    scrollPageToTop();
  }
  setSidebarOpen(false);
});
const brandLink = document.querySelector(".brand");
if (brandLink) {
  brandLink.addEventListener("click", () => {
    if (brandLink.getAttribute("href") === window.location.hash) {
      scrollPageToTop();
    }
  });
}
window.addEventListener("hashchange", renderPage);

renderPage();
