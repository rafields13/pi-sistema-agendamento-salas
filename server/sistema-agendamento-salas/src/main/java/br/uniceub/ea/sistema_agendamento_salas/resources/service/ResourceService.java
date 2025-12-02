package br.uniceub.ea.sistema_agendamento_salas.resources.service;

import br.uniceub.ea.sistema_agendamento_salas.resources.dto.ResourceDto;
import br.uniceub.ea.sistema_agendamento_salas.exceptions.ResourceNotFoundException;
import br.uniceub.ea.sistema_agendamento_salas.resources.model.Resource;
import br.uniceub.ea.sistema_agendamento_salas.resources.repository.ResourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;

    public ResourceService(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    @Transactional(readOnly = true)
    public List<ResourceDto> findAll() {
        return resourceRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ResourceDto findById(Long id) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recurso não" +
                        " encontrado com o id: " + id));
        return convertToDto(resource);
    }

    @Transactional
    public ResourceDto create(ResourceDto resourceDto) {
        Resource resource = new Resource();
        resource.setName(resourceDto.getName());
        resource.setDescription(resourceDto.getDescription());
        resource.setIconClass(resourceDto.getIconClass()); // ALTERAÇÃO
        Resource savedResource = resourceRepository.save(resource);
        return convertToDto(savedResource);
    }

    @Transactional
    public ResourceDto update(Long id, ResourceDto resourceDto) {
        Resource existingResource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recurso não encontrado com o id: " + id));
        existingResource.setName(resourceDto.getName());
        existingResource.setDescription(resourceDto.getDescription());
        existingResource.setIconClass(resourceDto.getIconClass()); // ALTERAÇÃO
        Resource updatedResource = resourceRepository.save(existingResource);
        return convertToDto(updatedResource);
    }

    @Transactional
    public void delete(Long id) {
        if (!resourceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Recurso não encontrado com o" +
                    " id: " + id);
        }
        resourceRepository.deleteById(id);
    }

    private ResourceDto convertToDto(Resource resource) {
        ResourceDto dto = new ResourceDto();
        dto.setId(resource.getId());
        dto.setName(resource.getName());
        dto.setDescription(resource.getDescription());
        dto.setIconClass(resource.getIconClass()); // ALTERAÇÃO
        return dto;
    }

    private Resource convertToEntity(ResourceDto dto) {
        Resource resource = new Resource();
        resource.setName(dto.getName());
        resource.setDescription(dto.getDescription());
        resource.setIconClass(dto.getIconClass()); // ALTERAÇÃO
        return resource;
    }
}
