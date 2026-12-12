import { baseApi } from './baseApi'

export const booksApi = baseApi.injectEndpoints({
  endpoints: (build) => ({
    getBooks: build.query({
      query: (params = {}) => ({ url: '/books', params }),
      providesTags: (result) =>
        result?.items
          ? [
              ...result.items.map(({ id }) => ({ type: 'Book', id })),
              { type: 'Book', id: 'LIST' },
            ]
          : [{ type: 'Book', id: 'LIST' }],
    }),
    getBook: build.query({
      query: (id) => `/books/${id}`,
      providesTags: (result, error, id) => [{ type: 'Book', id }],
    }),
    createBook: build.mutation({
      query: (body) => ({ url: '/books', method: 'POST', body }),
      invalidatesTags: [{ type: 'Book', id: 'LIST' }],
    }),
    updateBook: build.mutation({
      query: ({ id, ...body }) => ({ url: `/books/${id}`, method: 'PATCH', body }),
      invalidatesTags: (result, error, { id }) => [
        { type: 'Book', id },
        { type: 'Book', id: 'LIST' },
      ],
    }),
    deleteBook: build.mutation({
      query: (id) => ({ url: `/books/${id}`, method: 'DELETE' }),
      invalidatesTags: (result, error, id) => [
        { type: 'Book', id },
        { type: 'Book', id: 'LIST' },
        { type: 'Recipe', id: 'LIST' },
      ],
    }),
  }),
})

export const {
  useGetBooksQuery,
  useGetBookQuery,
  useCreateBookMutation,
  useUpdateBookMutation,
  useDeleteBookMutation,
} = booksApi
