<template>
  <image class="service-icon" :src="iconSrc" mode="aspectFit"></image>
</template>

<script>
const iconMap = {
  scan: `
    <svg xmlns="http://www.w3.org/2000/svg" width="72" height="72" viewBox="0 0 48 48" fill="none">
      <path d="M10 16V10H16" stroke="#22C55E" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>
      <path d="M32 10H38V16" stroke="#22C55E" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>
      <path d="M38 32V38H32" stroke="#22C55E" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>
      <path d="M16 38H10V32" stroke="#22C55E" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>
      <path d="M16 24H32" stroke="#22C55E" stroke-width="3" stroke-linecap="round"/>
    </svg>
  `,
  wallet: `
    <svg xmlns="http://www.w3.org/2000/svg" width="72" height="72" viewBox="0 0 48 48" fill="none">
      <path d="M8 14C8 11.7909 9.79086 10 12 10H36C38.2091 10 40 11.7909 40 14V34C40 36.2091 38.2091 38 36 38H12C9.79086 38 8 36.2091 8 34V14Z" stroke="#22C55E" stroke-width="3"/>
      <path d="M30 24H40V30H30C28.3431 30 27 28.6569 27 27V27C27 25.3431 28.3431 24 30 24Z" stroke="#22C55E" stroke-width="3"/>
      <circle cx="32.5" cy="27" r="1.5" fill="#22C55E"/>
    </svg>
  `,
  order: `
    <svg xmlns="http://www.w3.org/2000/svg" width="72" height="72" viewBox="0 0 48 48" fill="none">
      <path d="M12 8H36V40H12V8Z" stroke="#38BDF8" stroke-width="3" stroke-linejoin="round"/>
      <path d="M18 18H30" stroke="#38BDF8" stroke-width="3" stroke-linecap="round"/>
      <path d="M18 25H30" stroke="#38BDF8" stroke-width="3" stroke-linecap="round"/>
      <path d="M18 32H26" stroke="#38BDF8" stroke-width="3" stroke-linecap="round"/>
    </svg>
  `,
  bag: `
    <svg xmlns="http://www.w3.org/2000/svg" width="72" height="72" viewBox="0 0 48 48" fill="none">
      <path d="M10 18H38L36 38H12L10 18Z" stroke="#38BDF8" stroke-width="3" stroke-linejoin="round"/>
      <path d="M18 18V14C18 10.6863 20.6863 8 24 8V8C27.3137 8 30 10.6863 30 14V18" stroke="#38BDF8" stroke-width="3" stroke-linecap="round"/>
    </svg>
  `,
  camera: `
    <svg xmlns="http://www.w3.org/2000/svg" width="72" height="72" viewBox="0 0 48 48" fill="none">
      <path d="M8 16H16L19 12H29L32 16H40V36H8V16Z" stroke="#F59E0B" stroke-width="3" stroke-linejoin="round"/>
      <circle cx="24" cy="26" r="7" stroke="#F59E0B" stroke-width="3"/>
    </svg>
  `,
  grid: `
    <svg xmlns="http://www.w3.org/2000/svg" width="72" height="72" viewBox="0 0 48 48" fill="none">
      <rect x="9" y="9" width="12" height="12" rx="2" stroke="#F59E0B" stroke-width="3"/>
      <rect x="27" y="9" width="12" height="12" rx="2" stroke="#F59E0B" stroke-width="3"/>
      <rect x="9" y="27" width="12" height="12" rx="2" stroke="#F59E0B" stroke-width="3"/>
      <rect x="27" y="27" width="12" height="12" rx="2" stroke="#F59E0B" stroke-width="3"/>
    </svg>
  `,
  heart: `
    <svg xmlns="http://www.w3.org/2000/svg" width="72" height="72" viewBox="0 0 48 48" fill="none">
      <path d="M24 39C24 39 10 30.5 10 19C10 14.0294 14.0294 10 19 10C21.9671 10 24.5986 11.4389 26.25 13.6558C27.9014 11.4389 30.5329 10 33.5 10C38.4706 10 42.5 14.0294 42.5 19C42.5 30.5 28.5 39 28.5 39H24Z" stroke="#A78BFA" stroke-width="3" stroke-linejoin="round"/>
    </svg>
  `,
  setting: `
    <svg xmlns="http://www.w3.org/2000/svg" width="72" height="72" viewBox="0 0 48 48" fill="none">
      <path d="M24 14A10 10 0 1 0 24 34A10 10 0 1 0 24 14Z" stroke="#A78BFA" stroke-width="3"/>
      <path d="M24 6V10" stroke="#A78BFA" stroke-width="3" stroke-linecap="round"/>
      <path d="M24 38V42" stroke="#A78BFA" stroke-width="3" stroke-linecap="round"/>
      <path d="M42 24H38" stroke="#A78BFA" stroke-width="3" stroke-linecap="round"/>
      <path d="M10 24H6" stroke="#A78BFA" stroke-width="3" stroke-linecap="round"/>
      <path d="M36.7 11.3L33.9 14.1" stroke="#A78BFA" stroke-width="3" stroke-linecap="round"/>
      <path d="M14.1 33.9L11.3 36.7" stroke="#A78BFA" stroke-width="3" stroke-linecap="round"/>
      <path d="M36.7 36.7L33.9 33.9" stroke="#A78BFA" stroke-width="3" stroke-linecap="round"/>
      <path d="M14.1 14.1L11.3 11.3" stroke="#A78BFA" stroke-width="3" stroke-linecap="round"/>
    </svg>
  `,
  help: `
    <svg xmlns="http://www.w3.org/2000/svg" width="72" height="72" viewBox="0 0 48 48" fill="none">
      <path d="M24 42C33.9411 42 42 33.9411 42 24C42 14.0589 33.9411 6 24 6C14.0589 6 6 14.0589 6 24C6 33.9411 14.0589 42 24 42Z" stroke="#A78BFA" stroke-width="3"/>
      <path d="M19.5 18C19.5 15.5147 21.5147 13.5 24 13.5C26.4853 13.5 28.5 15.5147 28.5 18C28.5 20 27.4 21.1 25.8 22.1C24.4 23 24 23.8 24 25.5" stroke="#A78BFA" stroke-width="3" stroke-linecap="round"/>
      <circle cx="24" cy="32.5" r="1.8" fill="#A78BFA"/>
    </svg>
  `
}

function svgToDataUri(svg) {
  const encoded = encodeURIComponent(svg.replace(/\n/g, '').replace(/\s{2,}/g, ' ').trim())
  return `data:image/svg+xml;utf8,${encoded}`
}

export default {
  name: 'ProfileServiceIcon',
  props: {
    name: {
      type: String,
      required: true
    }
  },
  computed: {
    iconSrc() {
      return svgToDataUri(iconMap[this.name] || iconMap.help)
    }
  }
}
</script>

<style>
.service-icon {
  width: 30px;
  height: 30px;
}
</style>
