package mk.ukim.finki.wp.kol2025g2.service.impl;

import mk.ukim.finki.wp.kol2025g2.model.SkiResort;
import mk.ukim.finki.wp.kol2025g2.model.SkiSlope;
import mk.ukim.finki.wp.kol2025g2.model.SlopeDifficulty;
import mk.ukim.finki.wp.kol2025g2.model.exceptions.InvalidSkiSlopeIdException;
import mk.ukim.finki.wp.kol2025g2.repository.SkiSlopeRepository;
import mk.ukim.finki.wp.kol2025g2.service.SkiResortService;
import mk.ukim.finki.wp.kol2025g2.service.SkiSlopeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static mk.ukim.finki.wp.kol2025g2.service.FieldFilterSpecification.*;

@Service
@Transactional
public class SkiSlopeServiceImpl implements SkiSlopeService {
    private final SkiSlopeRepository skiSlopeRepository;
    private final SkiResortService skiResortService;

    public SkiSlopeServiceImpl(SkiSlopeRepository skiSlopeRepository, SkiResortService skiResortService) {
        this.skiSlopeRepository = skiSlopeRepository;
        this.skiResortService = skiResortService;
    }

    @Override
    public List<SkiSlope> listAll() {
        return skiSlopeRepository.findAll();
    }

    @Override
    public SkiSlope findById(Long id) {
        return skiSlopeRepository.findById(id).orElseThrow(InvalidSkiSlopeIdException::new);
    }

    @Override
    public SkiSlope create(String name, Integer length, SlopeDifficulty difficulty, Long skiResort) {
        if (name == null || name.isEmpty() ||
                length == null || length <= 0 ||
                skiSlopeRepository == null ||
                skiResort == null ) {
            throw new IllegalArgumentException();
        }

        SkiResort skiResortObject = skiResortService.findById(skiResort);

        SkiSlope skiSlope = new SkiSlope(name,length,difficulty,skiResortObject);
        return skiSlopeRepository.save(skiSlope);
    }

    @Override
    @Transactional
    public SkiSlope update(Long id, String name, Integer length, SlopeDifficulty difficulty, Long skiResort) {
        if (name == null || name.isEmpty() ||
                length == null || length <= 0 ||
                skiSlopeRepository == null ||
                skiResort == null ) {
            throw new IllegalArgumentException();
        }
        SkiSlope skiSlope = findById(id);
        SkiResort skiResortObject = skiResortService.findById(skiResort);

        skiSlope.setName(name);
        skiSlope.setLength(length);
        skiSlope.setDifficulty(difficulty);
        skiSlope.setSkiResort(skiResortObject);
        return skiSlopeRepository.save(skiSlope);
    }

    @Override
    public SkiSlope delete(Long id) {
        SkiSlope skiSlope = findById(id);
        skiSlopeRepository.delete(skiSlope);
        return skiSlope;
    }

    /**
     * This method closes a ski slope.
     *
     * @param id The ID of the ski slope we want to close.
     * @return The updated ski slope.
     * @throws InvalidSkiSlopeIdException If the ski slope with the given ID does not exist.
     */
    @Override
    public SkiSlope close(Long id) {
        SkiSlope skiSlope = skiSlopeRepository.findById(id).orElseThrow(InvalidSkiSlopeIdException::new);
        skiSlope.setClosed(true);
        return skiSlopeRepository.save(skiSlope);
    }

    /**
     * Returns a page of ski slopes that match the given criteria.
     *
     * @param name       Filters ski slopes whose names contain the specified text.
     * @param length     Filters ski slopes longer than the specified length in meters.
     * @param difficulty Filters ski slopes matching the specified difficulty level.
     * @param skiResort  Filters ski slopes belonging to the specified ski center.
     * @param pageNum    The page number
     * @param pageSize   The number of items per page
     * @return The page of ski slopes that match the given criteria.
     */
    @Override
    public Page<SkiSlope> findPage(String name, Integer length, SlopeDifficulty difficulty, Long skiResort, int pageNum, int pageSize) {
        Specification<SkiSlope> specification = Specification.allOf(
                filterContainsText(SkiSlope.class, "name", name),
                greaterThan(SkiSlope.class, "length", length),
                filterEqualsV(SkiSlope.class, "difficulty", difficulty),
                filterEquals(SkiSlope.class, "skiResort.id", skiResort)
        );

        return this.skiSlopeRepository.findAll(
                specification,
                PageRequest.of(pageNum, pageSize, Sort.by(Sort.Direction.ASC, "name")));

    }
}
