package com.app.campusvirtual.service;

import com.app.campusvirtual.domain.Tarea;
import com.app.campusvirtual.repository.TareaRepository;
import com.app.campusvirtual.service.dto.TareaDTO;
import com.app.campusvirtual.service.mapper.TareaMapper;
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
public class TareaService {

    private static final Logger LOG = LoggerFactory.getLogger(TareaService.class);

    private final TareaRepository tareaRepository;
    private final TareaMapper tareaMapper;
    private final SimpMessageSendingOperations messagingTemplate;

    public TareaService(TareaRepository tareaRepository, TareaMapper tareaMapper, SimpMessageSendingOperations messagingTemplate) {
        this.tareaRepository = tareaRepository;
        this.tareaMapper = tareaMapper;
        this.messagingTemplate = messagingTemplate;
    }

    public TareaDTO save(TareaDTO tareaDTO) {
        LOG.debug("Request to save Tarea : {}", tareaDTO);
        Tarea tarea = tareaMapper.toEntity(tareaDTO);
        tarea = tareaRepository.save(tarea);

        tareaRepository
            .findOneWithEagerRelationships(tarea.getId())
            .ifPresent(t -> {
                if (t.getTema() != null && t.getTema().getCurso() != null && t.getTema().getCurso().getAlumnoses() != null) {
                    t
                        .getTema()
                        .getCurso()
                        .getAlumnoses()
                        .forEach(u -> {
                            messagingTemplate.convertAndSend("/topic/notifications/" + u.getLogin(), "NUEVA_TAREA");
                        });
                }
            });

        return tareaMapper.toDto(tarea);
    }

    public TareaDTO update(TareaDTO tareaDTO) {
        LOG.debug("Request to update Tarea : {}", tareaDTO);
        Tarea tarea = tareaMapper.toEntity(tareaDTO);
        tarea = tareaRepository.save(tarea);
        return tareaMapper.toDto(tarea);
    }

    public Optional<TareaDTO> partialUpdate(TareaDTO tareaDTO) {
        LOG.debug("Request to partially update Tarea : {}", tareaDTO);

        return tareaRepository
            .findById(tareaDTO.getId())
            .map(existingTarea -> {
                tareaMapper.partialUpdate(existingTarea, tareaDTO);
                return existingTarea;
            })
            .map(tareaRepository::save)
            .map(tareaMapper::toDto);
    }

    public Page<TareaDTO> findAllWithEagerRelationships(Pageable pageable) {
        return tareaRepository.findAllWithEagerRelationships(pageable).map(tareaMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<TareaDTO> findOne(Long id) {
        LOG.debug("Request to get Tarea : {}", id);
        return tareaRepository.findOneWithEagerRelationships(id).map(tareaMapper::toDto);
    }

    public void delete(Long id) {
        LOG.debug("Request to delete Tarea : {}", id);
        tareaRepository.deleteById(id);
    }

    /**
     * Convierte una entidad Tarea a DTO (expuesto para el controlador de calendario).
     */
    @Transactional(readOnly = true)
    public TareaDTO mapToDto(Tarea tarea) {
        return tareaMapper.toDto(tarea);
    }
}
