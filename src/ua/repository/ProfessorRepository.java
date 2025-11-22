package ua.repository;

import ua.model.BaseEntity;
import ua.model.Professor;
import ua.model.enums.Departments;

import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class ProfessorRepository extends GenericRepository<Professor> {

    private static final Logger LOGGER = Logger.getLogger(ProfessorRepository.class.getName());

    public ProfessorRepository() {
        super(BaseEntity::getId);
    }

    public List<Professor> findByDepartment(Departments department) {
        LOGGER.info("Finding professors in: " + department);
        return getAll().stream()
                .filter(p -> p.getDepartment() == department)
                .collect(Collectors.toList());
    }
}