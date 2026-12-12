package com.inspirecamp7.myspringboot4lab.service;

import com.inspirecamp7.myspringboot4lab.controller.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.entity.BookDetail;
import com.inspirecamp7.myspringboot4lab.entity.Publisher;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.exception.ErrorCode;
import com.inspirecamp7.myspringboot4lab.repository.BookDetailRepository;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import com.inspirecamp7.myspringboot4lab.repository.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class BookService {
    private final BookRepository bookRepository;
    private final BookDetailRepository bookDetailRepository;
    private final PublisherRepository publisherRepository;

    // 모든 도서 조회
    public List<BookDTO.Response> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(BookDTO.Response::fromEntity)
                .collect(Collectors.toList());
    }

    // ID로 출판사와 상세정보를 포함한 도서 조회
    public BookDTO.Response getBookById(Long id) {
        Book book = bookRepository.findByIdWithAllDetails(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "id", id));
        return BookDTO.Response.fromEntity(book);
    }

    // ISBN으로 상세정보를 포함한 도서 조회
    public BookDTO.Response getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbnWithBookDetail(isbn)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "ISBN", isbn));
        return BookDTO.Response.fromEntity(book);
    }

    // 저자로 도서 검색
    public List<BookDTO.Response> getBooksByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author).stream()
                .map(BookDTO.Response::fromEntity)
                .collect(Collectors.toList());
    }

    // 제목으로 도서 검색
    public List<BookDTO.Response> getBooksByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(BookDTO.Response::fromEntity)
                .collect(Collectors.toList());
    }

    // 출판사별 도서 조회
    public List<BookDTO.Response> getBooksByPublisherId(Long publisherId) {
        if (!publisherRepository.existsById(publisherId)) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,
                    "Publisher", "id", publisherId);
        }
        return bookRepository.findByPublisherId(publisherId).stream()
                .map(BookDTO.Response::fromEntity)
                .collect(Collectors.toList());
    }

    // 도서와 상세정보 등록
    @Transactional
    public BookDTO.Response createBook(BookDTO.Request request) {
        Publisher publisher = publisherRepository.findById(request.getPublisherId())
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,
                        "Publisher", "id", request.getPublisherId()));
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException(ErrorCode.ISBN_DUPLICATE, request.getIsbn());
        }
        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .price(request.getPrice())
                .publishDate(request.getPublishDate())
                .publisher(publisher)
                .build();
        if (request.getDetailRequest() != null) {
            BookDTO.BookDetailDTO detailRequest = request.getDetailRequest();
            BookDetail detail = BookDetail.builder()
                    .description(detailRequest.getDescription())
                    .language(detailRequest.getLanguage())
                    .pageCount(detailRequest.getPageCount())
                    .publisher(detailRequest.getPublisher())
                    .coverImageUrl(detailRequest.getCoverImageUrl())
                    .edition(detailRequest.getEdition())
                    .book(book)
                    .build();
            book.setBookDetail(detail);
        }
        return BookDTO.Response.fromEntity(bookRepository.save(book));
    }

    // 도서와 상세정보 수정
    @Transactional
    public BookDTO.Response updateBook(Long id, BookDTO.Request request) {
        Book book = bookRepository.findByIdWithBookDetail(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "id", id));
        Publisher publisher = publisherRepository.findById(request.getPublisherId())
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,
                        "Publisher", "id", request.getPublisherId()));
        if (!book.getIsbn().equals(request.getIsbn()) &&
                bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException(ErrorCode.ISBN_DUPLICATE, request.getIsbn());
        }
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPrice(request.getPrice());
        book.setPublishDate(request.getPublishDate());
        book.setPublisher(publisher);
        if (request.getDetailRequest() != null) {
            BookDetail detail = book.getBookDetail();
            if (detail == null) {
                detail = new BookDetail();
                detail.setBook(book);
                book.setBookDetail(detail);
            }
            BookDTO.BookDetailDTO detailRequest = request.getDetailRequest();
            detail.setDescription(detailRequest.getDescription());
            detail.setLanguage(detailRequest.getLanguage());
            detail.setPageCount(detailRequest.getPageCount());
            detail.setPublisher(detailRequest.getPublisher());
            detail.setCoverImageUrl(detailRequest.getCoverImageUrl());
            detail.setEdition(detailRequest.getEdition());
        }
        return BookDTO.Response.fromEntity(bookRepository.save(book));
    }

    // 도서와 상세정보 삭제
    @Transactional
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,
                        "Book", "id", id));
        bookRepository.delete(book);
    }
}
