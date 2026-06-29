import axios from 'axios'

/**
 * 统一的 axios 实例。开发期 baseURL 为空，请求 /api/** 由 vite 代理转发到网关；
 * 生产可通过 VITE_API_BASE 指定网关地址。
 */
export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE ?? '',
  timeout: 30000
})
