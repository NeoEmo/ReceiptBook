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
  }),
})

export const { useGetBooksQuery, useGetBookQuery } = booksApi
