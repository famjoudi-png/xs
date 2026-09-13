// Global Reactive Store for Studio X
const Store = {
  state: {
    lang: localStorage.getItem('xstudio_lang') || 'fa',
    cmsToken: localStorage.getItem('xstudio_cms_token') || null,
    stats: null,
    hubs: [],
    services: [],
    phases: [],
    documents: [],
    agents: [],
    activeEngine: 'workflow'
  },

  listeners: [],

  subscribe(listener) {
    this.listeners.push(listener);
    return () => {
      this.listeners = this.listeners.filter(l => l !== listener);
    };
  },

  setState(newState) {
    this.state = { ...this.state, ...newState };
    this.listeners.forEach(listener => listener(this.state));
  },

  setLang(lang) {
    this.state.lang = lang;
    localStorage.setItem('xstudio_lang', lang);
    document.documentElement.setAttribute('dir', lang === 'fa' ? 'rtl' : 'ltr');
    document.documentElement.setAttribute('data-theme', lang);
    this.setState({ lang });
  }
};
