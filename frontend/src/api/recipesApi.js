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
    // книга тоже зависит от рецептов: на её странице меняется счётчик и список
    createRecipe: build.mutation({
      query: (body) => ({ url: '/recipes', method: 'POST', body }),
      invalidatesTags: ['Recipe', 'Book'],
    }),
    updateRecipe: build.mutation({
      query: ({ id, ...body }) => ({ url: `/recipes/${id}`, method: 'PATCH', body }),
      invalidatesTags: ['Recipe', 'Book'],
    }),
    deleteRecipe: build.mutation({
      query: (id) => ({ url: `/recipes/${id}`, method: 'DELETE' }),
      invalidatesTags: ['Recipe', 'Book'],
    }),
  }),
})

export const {
  useGetRecipesQuery,
  useGetRecipeQuery,
  useCreateRecipeMutation,
  useUpdateRecipeMutation,
  useDeleteRecipeMutation,
} = recipesApi
