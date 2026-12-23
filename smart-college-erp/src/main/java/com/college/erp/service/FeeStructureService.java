package com.college.erp.service;

import com.college.erp.entity.*;
import com.college.erp.repository.AcademicYearRepository;
import com.college.erp.repository.CourseRepository;
import com.college.erp.repository.FeeStructureRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FeeStructureService {

    private final FeeStructureRepository feeStructureRepository;
    private final CourseRepository courseRepository;
    private final AcademicYearRepository academicYearRepository;

    public FeeStructureService(
            FeeStructureRepository feeStructureRepository,
            CourseRepository courseRepository,
            AcademicYearRepository academicYearRepository) {

        this.feeStructureRepository = feeStructureRepository;
        this.courseRepository = courseRepository;
        this.academicYearRepository = academicYearRepository;
    }

    // =========================================================
    // CREATE FEE STRUCTURE
    // =========================================================
    public FeeStructure createFeeStructure(FeeStructure request) {

        validateRequest(request);

        Course course = courseRepository.findById(
                        request.getCourse().getId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Course not found"
                        ));

        AcademicYear academicYear =
                academicYearRepository.findById(
                                request.getAcademicYear().getId())
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Academic year not found"
                                ));

        boolean exists =
                feeStructureRepository
                        .existsByCourseIdAndAcademicYearIdAndAdmissionTypeAndSeatTypeAndInstitutionTypeAndFundingCategory(
                                course.getId(),
                                academicYear.getId(),
                                request.getAdmissionType(),
                                request.getSeatType(),
                                request.getInstitutionType(),
                                request.getFundingCategory()
                        );

        if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Fee structure already exists for this combination"
            );
        }

        FeeStructure feeStructure = new FeeStructure();

        feeStructure.setCourse(course);
        feeStructure.setAcademicYear(academicYear);
        feeStructure.setAdmissionType(request.getAdmissionType());
        feeStructure.setSeatType(request.getSeatType());
        feeStructure.setInstitutionType(request.getInstitutionType());
        feeStructure.setFundingCategory(request.getFundingCategory());

        if (request.getActive() == null) {
            feeStructure.setActive(true);
        } else {
            feeStructure.setActive(request.getActive());
        }

        return feeStructureRepository.save(feeStructure);
    }

    // =========================================================
    // GET ALL
    // =========================================================
    public List<FeeStructure> getAllFeeStructures() {
        return feeStructureRepository.findAll();
    }

    // =========================================================
    // GET BY ID
    // =========================================================
    public FeeStructure getFeeStructureById(Long id) {

        return feeStructureRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Fee structure not found"
                        ));
    }

    // =========================================================
    // GET BY COURSE
    // =========================================================
    public List<FeeStructure> getByCourse(Long courseId) {

        return feeStructureRepository.findByCourseId(courseId);
    }

    // =========================================================
    // GET BY ACADEMIC YEAR
    // =========================================================
    public List<FeeStructure> getByAcademicYear(Long academicYearId) {

        return feeStructureRepository.findByAcademicYearId(
                academicYearId);
    }

    // =========================================================
    // GET BY ADMISSION TYPE
    // =========================================================
    public List<FeeStructure> getByAdmissionType(
            AdmissionType admissionType) {

        return feeStructureRepository.findByAdmissionType(
                admissionType);
    }

    // =========================================================
    // GET BY SEAT TYPE
    // =========================================================
    public List<FeeStructure> getBySeatType(
            SeatType seatType) {

        return feeStructureRepository.findBySeatType(
                seatType);
    }

    // =========================================================
    // GET BY FUNDING CATEGORY
    // =========================================================
    public List<FeeStructure> getByFundingCategory(
            FundingCategory fundingCategory) {

        return feeStructureRepository.findByFundingCategory(
                fundingCategory);
    }

    // =========================================================
    // UPDATE
    // =========================================================
    public FeeStructure updateFeeStructure(
            Long id,
            FeeStructure request) {

        validateRequest(request);

        FeeStructure existing =
                feeStructureRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Fee structure not found"
                                ));

        Course course = courseRepository.findById(
                        request.getCourse().getId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Course not found"
                        ));

        AcademicYear academicYear =
                academicYearRepository.findById(
                                request.getAcademicYear().getId())
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Academic year not found"
                                ));

        boolean exists =
                feeStructureRepository
                        .existsByCourseIdAndAcademicYearIdAndAdmissionTypeAndSeatTypeAndInstitutionTypeAndFundingCategoryAndIdNot(
                                course.getId(),
                                academicYear.getId(),
                                request.getAdmissionType(),
                                request.getSeatType(),
                                request.getInstitutionType(),
                                request.getFundingCategory(),
                                id
                        );

        if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another fee structure already exists for this combination"
            );
        }

        existing.setCourse(course);
        existing.setAcademicYear(academicYear);
        existing.setAdmissionType(request.getAdmissionType());
        existing.setSeatType(request.getSeatType());
        existing.setInstitutionType(request.getInstitutionType());
        existing.setFundingCategory(request.getFundingCategory());

        if (request.getActive() != null) {
            existing.setActive(request.getActive());
        }

        return feeStructureRepository.save(existing);
    }

    // =========================================================
    // DELETE
    // =========================================================
    public void deleteFeeStructure(Long id) {

        FeeStructure existing =
                feeStructureRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Fee structure not found"
                                ));

        feeStructureRepository.delete(existing);
    }

    // =========================================================
    // VALIDATION
    // =========================================================
    private void validateRequest(FeeStructure request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Fee structure data is required"
            );
        }

        if (request.getCourse() == null ||
                request.getCourse().getId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Course is required"
            );
        }

        if (request.getAcademicYear() == null ||
                request.getAcademicYear().getId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Academic year is required"
            );
        }

        if (request.getAdmissionType() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Admission type is required"
            );
        }

        if (request.getSeatType() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Seat type is required"
            );
        }

        if (request.getInstitutionType() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Institution type is required"
            );
        }

        if (request.getFundingCategory() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Funding category is required"
            );
        }
    }
}