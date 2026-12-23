package com.college.erp.service;

import com.college.erp.entity.FeeComponent;
import com.college.erp.repository.FeeComponentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FeeComponentService {

    private final FeeComponentRepository feeComponentRepository;

    public FeeComponentService(
            FeeComponentRepository feeComponentRepository) {
        this.feeComponentRepository = feeComponentRepository;
    }

    // =========================================================
    // CREATE FEE COMPONENT
    // =========================================================
    public FeeComponent createFeeComponent(FeeComponent feeComponent) {

        if (feeComponent.getCode() == null ||
                feeComponent.getCode().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Fee component code is required"
            );
        }

        if (feeComponent.getName() == null ||
                feeComponent.getName().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Fee component name is required"
            );
        }

        String code = feeComponent.getCode().trim().toUpperCase();

        if (feeComponentRepository.existsByCode(code)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Fee component with this code already exists"
            );
        }

        feeComponent.setCode(code);

        if (feeComponent.getActive() == null) {
            feeComponent.setActive(true);
        }

        return feeComponentRepository.save(feeComponent);
    }

    // =========================================================
    // GET ALL FEE COMPONENTS
    // =========================================================
    public List<FeeComponent> getAllFeeComponents() {
        return feeComponentRepository.findAll();
    }

    // =========================================================
    // GET FEE COMPONENT BY ID
    // =========================================================
    public FeeComponent getFeeComponentById(Long id) {

        return feeComponentRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Fee component not found"
                        ));
    }

    // =========================================================
    // UPDATE FEE COMPONENT
    // =========================================================
    public FeeComponent updateFeeComponent(
            Long id,
            FeeComponent request) {

        FeeComponent existing =
                feeComponentRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Fee component not found"
                                ));

        if (request.getCode() == null ||
                request.getCode().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Fee component code is required"
            );
        }

        if (request.getName() == null ||
                request.getName().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Fee component name is required"
            );
        }

        String code = request.getCode().trim().toUpperCase();

        if (feeComponentRepository
                .existsByCodeAndIdNot(code, id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Fee component with this code already exists"
            );
        }

        existing.setCode(code);
        existing.setName(request.getName().trim());
        existing.setDescription(request.getDescription());
        existing.setActive(
                request.getActive() != null
                        ? request.getActive()
                        : true
        );

        return feeComponentRepository.save(existing);
    }

    // =========================================================
    // DELETE FEE COMPONENT
    // =========================================================
    public void deleteFeeComponent(Long id) {

        FeeComponent existing =
                feeComponentRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Fee component not found"
                                ));

        feeComponentRepository.delete(existing);
    }
}