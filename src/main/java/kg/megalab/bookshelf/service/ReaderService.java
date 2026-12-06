
package kg.megalab.bookshelf.service;

import kg.megalab.bookshelf.dto.ReaderCreateRequest;
import kg.megalab.bookshelf.dto.ReaderUpdateRequest;
import kg.megalab.bookshelf.dto.ReaderResponse;
import kg.megalab.bookshelf.entity.Reader;
import kg.megalab.bookshelf.exception.BusinessRuleException;
import kg.megalab.bookshelf.exception.ResourceNotFoundException;
import kg.megalab.bookshelf.mapper.ReaderMapper;
import kg.megalab.bookshelf.repository.ReaderRepository;
import kg.megalab.bookshelf.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReaderService
{
    private final ReaderRepository readerRepository;
    private final LoanRepository loanRepository;
    private final ReaderMapper readerMapper;

    public ReaderService(ReaderRepository readerRepository, LoanRepository loanRepository, ReaderMapper readerMapper)
    {
        this.readerRepository = readerRepository;
        this.loanRepository = loanRepository;
        this.readerMapper = readerMapper;
    }

    @Transactional
    public ReaderResponse create(ReaderCreateRequest request)
    {
        if (readerRepository.existsByEmail(request.email()))
        {
            throw new BusinessRuleException("Email уже используется");
        }

        Reader reader = new Reader(
                request.fullName(),
                request.email(),
                request.phone()
        );

        return readerMapper.toResponse(readerRepository.save(reader));
    }

    @Transactional(readOnly = true)
    public List<ReaderResponse> findAll()
    {
        return readerRepository.findAll()
                .stream()
                .map(readerMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReaderResponse findById(Long id)
    {
        return readerMapper.toResponse(getReaderOrThrow(id));
    }

    @Transactional
    public ReaderResponse update(Long id, ReaderUpdateRequest request)
    {
        Reader reader = getReaderOrThrow(id);

        if (readerRepository.existsByEmailAndIdNot(request.email(), id))
        {
            throw new BusinessRuleException("Email уже используется");
        }

        reader.updateDetails(
                request.fullName(),
                request.email(),
                request.phone()
        );

        return readerMapper.toResponse(reader);
    }

    @Transactional
    public void delete(Long id)
    {
        Reader reader = getReaderOrThrow(id);

        if (loanRepository.existsByReaderId(id))
        {
            throw new BusinessRuleException(
                    "У читателя есть история выдач, удалить его нельзя"
            );
        }

        readerRepository.delete(reader);
    }

    private Reader getReaderOrThrow(Long id)
    {
        return readerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Читатель с ID " + id + " не найден"
                ));
    }
}
