package com.app.campusvirtual.service;

import com.app.campusvirtual.domain.Material;
import com.app.campusvirtual.repository.MaterialRepository;
import com.app.campusvirtual.service.dto.MaterialDTO;
import com.app.campusvirtual.service.mapper.MaterialMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MaterialService {

    private static final Logger LOG = LoggerFactory.getLogger(MaterialService.class);

    private final MaterialRepository materialRepository;
    private final MaterialMapper materialMapper;
    private final SimpMessageSendingOperations messagingTemplate;

    public MaterialService(
        MaterialRepository materialRepository,
        MaterialMapper materialMapper,
        SimpMessageSendingOperations messagingTemplate
    ) {
        this.materialRepository = materialRepository;
        this.materialMapper = materialMapper;
        this.messagingTemplate = messagingTemplate;
    }

    public MaterialDTO save(MaterialDTO materialDTO) {
        LOG.debug("Request to save Material : {}", materialDTO);
        Material material = materialMapper.toEntity(materialDTO);
        material = materialRepository.save(material);

        materialRepository
            .findOneWithEagerRelationships(material.getId())
            .ifPresent(m -> {
                if (m.getTema() != null && m.getTema().getCurso() != null && m.getTema().getCurso().getAlumnoses() != null) {
                    m
                        .getTema()
                        .getCurso()
                        .getAlumnoses()
                        .forEach(u -> {
                            messagingTemplate.convertAndSend("/topic/notifications/" + u.getLogin(), "NUEVO_MATERIAL");
                        });
                }
            });

        return materialMapper.toDto(material);
    }

    public MaterialDTO update(MaterialDTO materialDTO) {
        LOG.debug("Request to update Material : {}", materialDTO);
        Material material = materialMapper.toEntity(materialDTO);
        material = materialRepository.save(material);
        return materialMapper.toDto(material);
    }

    public Optional<MaterialDTO> partialUpdate(MaterialDTO materialDTO) {
        LOG.debug("Request to partially update Material : {}", materialDTO);

        return materialRepository
            .findById(materialDTO.getId())
            .map(existingMaterial -> {
                materialMapper.partialUpdate(existingMaterial, materialDTO);
                return existingMaterial;
            })
            .map(materialRepository::save)
            .map(materialMapper::toDto);
    }

    public Page<MaterialDTO> findAllWithEagerRelationships(Pageable pageable) {
        return materialRepository.findAllWithEagerRelationships(pageable).map(materialMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<MaterialDTO> findOne(Long id) {
        LOG.debug("Request to get Material : {}", id);
        return materialRepository.findOneWithEagerRelationships(id).map(materialMapper::toDto);
    }

    public void delete(Long id) {
        LOG.debug("Request to delete Material : {}", id);
        materialRepository.deleteById(id);
    }
}
