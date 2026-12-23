package com.college.erp.service;

import com.college.erp.entity.FeeComponent;
import com.college.erp.entity.FeeStructure;
import com.college.erp.entity.FeeStructureComponent;
import com.college.erp.repository.FeeComponentRepository;
import com.college.erp.repository.FeeStructureComponentRepository;
import com.college.erp.repository.FeeStructureRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class FeeStructureComponentService {

    private final FeeStructureComponentRepository repository;
    private final FeeStructureRepository feeStructureRepository;
    private final FeeComponentRepository feeComponentRepository;

    public FeeStructureComponentService(
            FeeStructureComponentRepository repository,
            FeeStructureRepository feeStructureRepository,
            FeeComponentRepository feeComponentRepository) {

        this.repository = repository;
        this.feeStructureRepository = feeStructureRepository;
        this.feeComponentRepository = feeComponentRepository;
    }

    public FeeStructureComponent create(
            Long feeStructureId,
            Long feeComponentId,
            BigDecimal amount,
            Boolean mandatory) {

        validateAmount(amount);

        FeeStructure feeStructure = feeStructureRepository.findById(feeStructureId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Fee structure not found"));

        FeeComponent feeComponent = feeComponentRepository.findById(feeComponentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Fee component not found"));

        if (repository.existsByFeeStructureIdAndFeeComponentId(
                feeStructureId, feeComponentId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This fee component already exists in the fee structure");
        }

        FeeStructureComponent component = new FeeStructureComponent();
        component.setFeeStructure(feeStructure);
        component.setFeeComponent(feeComponent);
        component.setAmount(amount);
        component.setMandatory(mandatory == null || mandatory);

        return repository.save(component);
    }

    public List<FeeStructureComponent> getAll() {
        return repository.findAll();
    }

    public FeeStructureComponent getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fee structure component not found"));
    }

    public List<FeeStructureComponent> getByFeeStructure(Long feeStructureId) {

        if (!feeStructureRepository.existsById(feeStructureId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Fee structure not found");
        }

        return repository.findByFeeStructureId(feeStructureId);
    }

    public FeeStructureComponent update(
            Long id,
            Long feeStructureId,
            Long feeComponentId,
            BigDecimal amount,
            Boolean mandatory) {

        validateAmount(amount);

        FeeStructureComponent existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fee structure component not found"));

        FeeStructure feeStructure = feeStructureRepository.findById(feeStructureId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fee structure not found"));

        FeeComponent feeComponent = feeComponentRepository.findById(feeComponentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fee component not found"));

        if (repository.existsByFeeStructureIdAndFeeComponentIdAndIdNot(
                feeStructureId, feeComponentId, id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This fee component already exists in the fee structure");
        }

        existing.setFeeStructure(feeStructure);
        existing.setFeeComponent(feeComponent);
        existing.setAmount(amount);

        if (mandatory != null) {
            existing.setMandatory(mandatory);
        }

        return repository.save(existing);
    }

    public void delete(Long id) {

        FeeStructureComponent existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fee structure component not found"));

        repository.delete(existing);
    }

    private void validateAmount(BigDecimal amount) {

        if (amount == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Fee amount is required");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Fee amount must be greater than zero");
        }
    }
}
