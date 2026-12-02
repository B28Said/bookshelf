
package kg.megalab.bookshelf.service;

import kg.megalab.bookshelf.dto.AuthorCreateRequest;
import kg.megalab.bookshelf.dto.AuthorUpdateRequest;
import kg.megalab.bookshelf.dto.AuthorResponse;
import kg.megalab.bookshelf.entity.Author;
import kg.megalab.bookshelf.exception.BusinessRuleException;
import kg.megalab.bookshelf.mapper.AuthorMapper;
import kg.megalab.bookshelf.repository.AuthorRepository;
import org.springframework.stereotype.Service;
import kg.megalab.bookshelf.exception.ResourceNotFoundException;
import kg.megalab.bookshelf.repository.BookRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthorService
{
    private final AuthorRepository authorRepository;
    private final AuthorMapper authorMapper;
    private final BookRepository bookRepository;

    public AuthorService(AuthorRepository authorRepository, AuthorMapper authorMapper, BookRepository bookRepository)
    {
        this.authorRepository = authorRepository;
        this.authorMapper = authorMapper;
        this.bookRepository = bookRepository;
    }

    public AuthorResponse create(AuthorCreateRequest request)
    {
        Author author = new Author(
                request.fullName(),
                request.birthYear()
        );

        Author savedAuthor = authorRepository.save(author);

        return authorMapper.toResponse(savedAuthor);
    }

    public List<AuthorResponse> findAll()
    {
        return authorRepository.findAll()
                .stream()
                .map(authorMapper::toResponse)
                .toList();
    }

    public AuthorResponse findById(Long id)
    {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Автор с ID " + id + " не найден"
                ));

        return authorMapper.toResponse(author);
    }

    public AuthorResponse update(Long id, AuthorUpdateRequest request)
    {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Автор с ID " + id + " не найден"
                ));

        author.updateDetails(request.fullName(), request.birthYear());

        Author updatedAuthor = authorRepository.save(author);

        return authorMapper.toResponse(updatedAuthor);
    }

    @Transactional
    public void delete(Long id)
    {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Автор с ID " + id + " не найден"
                ));

        if (bookRepository.existsByAuthorsId(id))
        {
            throw new BusinessRuleException(
                    "У автора есть связанные книги, удалить его нельзя"
            );
        }

        authorRepository.delete(author);
    }
}
