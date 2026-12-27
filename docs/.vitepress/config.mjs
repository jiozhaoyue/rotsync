import { defineConfig } from 'vitepress';

export default defineConfig({
  base: '/rotsync/',
  cleanUrls: true,
  ignoreDeadLinks: true,
  srcExclude: [],
  rewrites: {
    'index.en.md': 'en/index.md',
  },
  locales: {
    root: {
      label: '简体中文',
      lang: 'zh-CN',
      title: 'RotSync',
      description: 'Android 方向传感器与主屏旋转同步模块',
      themeConfig: {
        nav: [
          { text: '首页', link: '/' },
          
          { text: 'GitHub', link: 'https://github.com/jiozhaoyue/rotsync' },
        ],
      },
    },
    en: {
      label: 'English',
      lang: 'en-US',
      title: 'RotSync',
      description: 'Android Orientation Sensor & Display Rotation Sync',
      themeConfig: {
        nav: [
          { text: 'Home', link: '/en/' },
          { text: 'GitHub', link: 'https://github.com/jiozhaoyue/rotsync' },
        ],
      },
    },
  },
  themeConfig: {
    search: { provider: 'local' },
    socialLinks: [{ icon: 'github', link: 'https://github.com/jiozhaoyue/rotsync' }],
  },
});
