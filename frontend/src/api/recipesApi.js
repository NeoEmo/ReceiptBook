import { baseApi } from './baseApi'

export const recipesApi = baseApi.injectEndpoints({
  endpoints: (build) => ({
    getRecipes: build.query({
      query: (params = {}) => ({ url: '/recipes', params }),
      providesTags: (result) =>
        result?.items
          ? [
              ...result.items.map(({ id }) => ({ type: 'Recipe', id })),
              { type: 'Recipe', id: 'LIST' },
            ]
          : [{ type: 'Recipe', id: 'LIST' }],
    }),
    getRecipe: build.query({
      query: (id) => `/recipes/${id}`,
      providesTags: (result, error, id) => [{ type: 'Recipe', id }],
    }),
  }),
})

export const { useGetRecipesQuery, useGetRecipeQuery } = recipesApi
