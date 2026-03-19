package com.app.campusvirtual.domain;

import static com.app.campusvirtual.domain.ChatTestSamples.*;
import static com.app.campusvirtual.domain.CursoTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.app.campusvirtual.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ChatTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Chat.class);
        Chat chat1 = getChatSample1();
        Chat chat2 = new Chat();
        assertThat(chat1).isNotEqualTo(chat2);

        chat2.setId(chat1.getId());
        assertThat(chat1).isEqualTo(chat2);

        chat2 = getChatSample2();
        assertThat(chat1).isNotEqualTo(chat2);
    }

    @Test
    void cursoTest() {
        Chat chat = getChatRandomSampleGenerator();
        Curso cursoBack = getCursoRandomSampleGenerator();

        chat.setCurso(cursoBack);
        assertThat(chat.getCurso()).isEqualTo(cursoBack);

        chat.curso(null);
        assertThat(chat.getCurso()).isNull();
    }
}
