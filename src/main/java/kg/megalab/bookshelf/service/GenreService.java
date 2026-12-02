
package kg.megalab.bookshelf.service;

import kg.megalab.bookshelf.dto.GenreCreateRequest;
import kg.megalab.bookshelf.dto.GenreUpdateRequest;
import kg.megalab.bookshelf.dto.GenreResponse;
import kg.megalab.bookshelf.entity.Genre;
import kg.megalab.bookshelf.exception.BusinessRuleException;
import kg.megalab.bookshelf.exception.ResourceNotFoundException;
import kg.megalab.bookshelf.mapper.GenreMapper;
import kg.megalab.bookshelf.repository.GenreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import kg.megalab.bookshelf.repository.BookRepository;

import java.util.List;

@Service
public class GenreService
{
    private final GenreRepository genreRepository;
    private final GenreMapper genreMapper;
    private final BookRepository bookRepository;

    public GenreService(GenreRepository genreRepository, GenreMapper genreMapper, BookRepository bookRepository)
    {
        this.genreRepository = genreRepository;
        this.genreMapper = genreMapper;
        this.bookRepository = bookRepository;
    }

    @Transactional
    public GenreResponse create(GenreCreateRequest request)
    {
        if (genreRepository.existsByName(request.name()))
        {
            throw new BusinessRuleException("Жанр с таким названием уже существует");
        }

        Genre genre = new Genre(request.name());

        return genreMapper.toResponse(genreRepository.save(genre));
    }

    @Transactional(readOnly = true)
    public List<GenreResponse> findAll()
    {
        return genreRepository.findAll()
                .stream()
                .map(genreMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public GenreResponse findById(Long id)
    {
        return genreMapper.toResponse(getGenreOrThrow(id));
    }

    @Transactional
    public GenreResponse update(Long id, GenreUpdateRequest request)
    {
        Genre genre = getGenreOrThrow(id);

        if (genreRepository.existsByNameAndIdNot(request.name(), id))
        {
            throw new BusinessRuleException("Жанр с таким названием уже существует");
        }

        genre.updateDetails(request.name());

        return genreMapper.toResponse(genre);
    }


    @Transactional
    public void delete(Long id)
    {
        Genre genre = getGenreOrThrow(id);

        if (bookRepository.existsByGenresId(id))
        {
            throw new BusinessRuleException(
                    "С жанром связаны книги, удалить его нельзя"
            );
        }

        genreRepository.delete(genre);
    }


    private Genre getGenreOrThrow(Long id)
    {
        return genreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Жанр с ID " + id + " не найден"
                ));
    }
}
