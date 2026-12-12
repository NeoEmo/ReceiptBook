import { baseApi } from './baseApi'

// Счётчик рецептов на странице книги меняется вместе со списком рецептов
function bookTags(bookId) {
  return bookId
    ? [{ type: 'Book', id: bookId }, { type: 'Book', id: 'LIST' }]
    : [{ type: 'Book', id: 'LIST' }]
}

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
    createRecipe: build.mutation({
      query: (body) => ({ url: '/recipes', method: 'POST', body }),
      invalidatesTags: (result) => [{ type: 'Recipe', id: 'LIST' }, ...bookTags(result?.bookId)],
    }),
    updateRecipe: build.mutation({
      query: ({ id, ...body }) => ({ url: `/recipes/${id}`, method: 'PATCH', body }),
      invalidatesTags: (result, error, { id }) => [
        { type: 'Recipe', id },
        { type: 'Recipe', id: 'LIST' },
        ...bookTags(result?.bookId),
      ],
    }),
    deleteRecipe: build.mutation({
      query: (id) => ({ url: `/recipes/${id}`, method: 'DELETE' }),
      invalidatesTags: (result, error, id) => [{ type: 'Recipe', id }, { type: 'Recipe', id: 'LIST' }],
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
