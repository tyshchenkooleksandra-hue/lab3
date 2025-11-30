package ua.web.servlet;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.model.Student;
import ua.repository.StudentRepository;
import ua.service.FileService;
import ua.util.AppContext;
import ua.util.ConfigManager;
import ua.util.ValidatorUtil;

import java.io.IOException;
import java.util.Optional;
import java.util.logging.Logger;

@WebServlet("/api/students/*")
public class StudentServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(StudentServlet.class.getName());
    private final StudentRepository repository = AppContext.get().getStudentRepository();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void init() throws ServletException {
        mapper.registerModule(new JavaTimeModule());
        mapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        mapper.setVisibility(PropertyAccessor.GETTER, JsonAutoDetect.Visibility.NONE);
        mapper.setVisibility(PropertyAccessor.SETTER, JsonAutoDetect.Visibility.NONE);
        LOGGER.info("StudentServlet initialized");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        resp.setContentType("application/json");
        LOGGER.info("GET request: " + pathInfo);

        if (pathInfo == null || pathInfo.equals("/")) {
            mapper.writeValue(resp.getOutputStream(), repository.getAll());
        } else {
            String id = pathInfo.substring(1);
            Optional<Student> student = repository.findByIdentity(id);
            if (student.isPresent()) {
                mapper.writeValue(resp.getOutputStream(), student.get());
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Student not found");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        LOGGER.info("POST request: create student");
        try {
            Student student = mapper.readValue(req.getInputStream(), Student.class);
            ValidatorUtil.validate(student);

            boolean added = repository.add(student);

            if (added) {
                saveChanges();
                resp.setStatus(HttpServletResponse.SC_CREATED);
                mapper.writeValue(resp.getOutputStream(), student);
            } else {
                resp.sendError(HttpServletResponse.SC_CONFLICT, "Student with this ID already exists");
            }
        } catch (Exception e) {
            LOGGER.severe("Error processing POST: " + e.getMessage());
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid data: " + e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID required");
            return;
        }

        String id = pathInfo.substring(1);
        LOGGER.info("PUT request for ID: " + id);

        Optional<Student> existing = repository.findByIdentity(id);
        if (existing.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            Student updatedData = mapper.readValue(req.getInputStream(), Student.class);
            Student student = existing.get();

            student.setFirstName(updatedData.getFirstName());
            student.setLastName(updatedData.getLastName());

            saveChanges();
            mapper.writeValue(resp.getOutputStream(), student);
        } catch (Exception e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID required");
            return;
        }

        String id = pathInfo.substring(1);
        LOGGER.info("DELETE request for ID: " + id);

        Optional<Student> s = repository.findByIdentity(id);
        if (s.isPresent()) {
            repository.delete(s.get());
            saveChanges();
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @SuppressWarnings("unchecked")
    private void saveChanges() {
        String path = ConfigManager.get("data.students.json");
        try {
            FileService<Student> fileService = (FileService<Student>) AppContext.get().getFileService();
            fileService.save(repository.getAll(), path);
        } catch (Exception e) {
            LOGGER.severe("Failed to save changes to file: " + e.getMessage());
        }
    }
}