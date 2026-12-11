import { baseApi } from './baseApi'

export const authApi = baseApi.injectEndpoints({
  endpoints: (build) => ({
    login: build.mutation({
      query: (credentials) => ({ url: '/auth/login', method: 'POST', body: credentials }),
    }),
    register: build.mutation({
      query: (user) => ({ url: '/users', method: 'POST', body: user }),
    }),
    // Провайдеры входа (сейчас только Google) — публичный конфиг, без него кнопка не показывается
    getAuthProviders: build.query({
      query: () => '/auth/providers',
    }),
    // Обмен Google ID token на нашу пару access-токен + refresh-cookie
    googleLogin: build.mutation({
      query: (idToken) => ({ url: '/auth/google', method: 'POST', body: { idToken } }),
    }),
    logout: build.mutation({
      query: () => ({ url: '/auth/logout', method: 'POST' }),
    }),
    getMe: build.query({
      query: () => '/users/me',
      providesTags: ['User'],
    }),
    updateMe: build.mutation({
      query: (body) => ({ url: '/users/me', method: 'PATCH', body }),
      invalidatesTags: ['User'],
    }),
  }),
})

export const {
  useLoginMutation,
  useRegisterMutation,
  useGetAuthProvidersQuery,
  useGoogleLoginMutation,
  useLogoutMutation,
  useGetMeQuery,
  useUpdateMeMutation,
} = authApi
