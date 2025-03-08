package cvut.fel.cz.core.mapper;

import cvut.fel.cz.core.config.ModelMapperConfig;
import java.util.List;
import java.util.stream.Collectors;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
/**
 * GenericMapper provides basic object mapping functionality for converting
 * entities to DTOs and vice versa.
 * <p>
 * It uses {@link ModelMapper} for automatic field mapping.
 * <p>
 * See configurations in {@link ModelMapperConfig}.
 *
 * @param <T> Entity Type
 * @param <D> DTO Type
 */
public abstract class GenericMapper<T, D> {

    @Autowired
    protected ModelMapper modelMapper;

    /**
     * Converts an entity to its corresponding DTO.
     *
     * @param entity   The entity to convert.
     * @param dtoClass The DTO class type.
     * @return Mapped DTO object.
     */
    public D toDTO(T entity, Class<D> dtoClass) {
        return modelMapper.map(entity, dtoClass);
    }

    /**
     * Converts a DTO back to its corresponding entity.
     *
     * @param dto         The DTO to convert.
     * @param entityClass The Entity class type.
     * @return Mapped Entity object.
     */
    public T toEntity(D dto, Class<T> entityClass) {
        return modelMapper.map(dto, entityClass);
    }

    /**
     * Converts a list of entities to a list of DTOs.
     *
     * @param entityList List of entities.
     * @param dtoClass   The DTO class type.
     * @return List of mapped DTOs.
     */
    public List<D> toDTOList(List<T> entityList, Class<D> dtoClass) {
        return entityList.stream()
                .map(entity -> modelMapper.map(entity, dtoClass))
                .collect(Collectors.toList());
    }

    /**
     * Converts a list of DTOs back to a list of entities.
     *
     * @param dtoList    List of DTOs.
     * @param entityClass The Entity class type.
     * @return List of mapped entities.
     */
    public List<T> toEntityList(List<D> dtoList, Class<T> entityClass) {
        return dtoList.stream()
                .map(dto -> modelMapper.map(dto, entityClass))
                .collect(Collectors.toList());
    }

}
