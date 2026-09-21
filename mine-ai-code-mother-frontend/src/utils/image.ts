export const getCoverUrl = (cover?: string) => {
  if (!cover) {
    return ''
  }
  if (/^https?:\/\//i.test(cover) || cover.startsWith('/') || /^data:/i.test(cover)) {
    return cover
  }
  if (cover.startsWith('//')) {
    return `https:${cover}`
  }
  return `https://${cover}`
}
