import { baseApi } from './baseApi'

export const dictionariesApi = baseApi.injectEndpoints({
  endpoints: (build) => ({
    getCategories: build.query({
      query: () => '/categories',
      providesTags: ['Category'],
    }),
    searchTags: build.query({
      query: ({ q = '', limit = 20 } = {}) => ({
        url: '/tags',
        params: { q, limit },
      }),
      providesTags: ['Tag'],
    }),
    getTag: build.query({
      query: (id) => `/tags/${id}`,
      providesTags: (result, error, id) => [{ type: 'Tag', id }],
    }),
    searchIngredients: build.query({
      query: ({ q = '', limit = 20 } = {}) => ({
        url: '/ingredients',
        params: { q, limit },
      }),
      providesTags: ['Ingredient'],
    }),
  }),
})

export const {
  useGetCategoriesQuery,
  useSearchTagsQuery,
  useGetTagQuery,
  useSearchIngredientsQuery,
} = dictionariesApi
