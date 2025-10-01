package de.sopro.servicetests;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import de.sopro.model.Attribute;
import de.sopro.model.Conditiontype;
import de.sopro.model.Form;
import de.sopro.model.Trigger;
import de.sopro.repository.AttributeRepository;
import de.sopro.repository.FormRepository;
import de.sopro.repository.TriggerRepository;
import de.sopro.service.TriggerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

public class TriggerServiceTests {
    private AttributeRepository attributeRepository;
    private TriggerRepository triggerRepository;
    private FormRepository formRepository;
    private TriggerService triggerService;

    @BeforeEach
    void setUp() {
        attributeRepository = mock(AttributeRepository.class);
        triggerRepository = mock(TriggerRepository.class);
        formRepository = mock(FormRepository.class);

        triggerService = new TriggerService(attributeRepository, triggerRepository, formRepository);

    }

    @Test
    void checkTrigger_returnTrue() {
        Long formId = 111L;
        Form form = new Form();

        Attribute attribute = new Attribute();
        attribute.setName("age");
        attribute.setForm(form);
        Trigger trigger = new Trigger();
        trigger.setAttribute(attribute);
        trigger.setConditiontype(Conditiontype.GREATER);
        trigger.setRightCondition("18");

        when(formRepository.findById(111L)).thenReturn(Optional.of(form));
        when(attributeRepository.findByForm(form)).thenReturn(List.of(attribute));
        when(triggerRepository.findByAttribute(attribute)).thenReturn(List.of(trigger));

        Map<String, Object> dataObject = new HashMap<>();
        dataObject.put("age", 20);

        Boolean result = triggerService.checkTrigger(formId, dataObject);
        assertTrue(result, "Trigger sollte aktiv sein (20>18)");

        verify(formRepository, times(1)).findById(111L);
        verify(attributeRepository, times(1)).findByForm(form);
        verify(triggerRepository, times(1)).findByAttribute(attribute);

    }

}
