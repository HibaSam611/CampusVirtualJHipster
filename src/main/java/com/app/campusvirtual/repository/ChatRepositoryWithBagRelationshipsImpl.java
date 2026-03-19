package com.app.campusvirtual.repository;

import com.app.campusvirtual.domain.Chat;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class ChatRepositoryWithBagRelationshipsImpl implements ChatRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String CHATS_PARAMETER = "chats";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Chat> fetchBagRelationships(Optional<Chat> chat) {
        return chat.map(this::fetchUsuarioses);
    }

    @Override
    public Page<Chat> fetchBagRelationships(Page<Chat> chats) {
        return new PageImpl<>(fetchBagRelationships(chats.getContent()), chats.getPageable(), chats.getTotalElements());
    }

    @Override
    public List<Chat> fetchBagRelationships(List<Chat> chats) {
        return Optional.of(chats).map(this::fetchUsuarioses).orElse(Collections.emptyList());
    }

    Chat fetchUsuarioses(Chat result) {
        return entityManager
            .createQuery("select chat from Chat chat left join fetch chat.usuarioses where chat.id = :id", Chat.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<Chat> fetchUsuarioses(List<Chat> chats) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, chats.size()).forEach(index -> order.put(chats.get(index).getId(), index));
        List<Chat> result = entityManager
            .createQuery("select chat from Chat chat left join fetch chat.usuarioses where chat in :chats", Chat.class)
            .setParameter(CHATS_PARAMETER, chats)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
