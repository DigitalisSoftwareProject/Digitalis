package de.sopro.service;

import de.sopro.model.Trigger;
import de.sopro.model.Attribute;
import de.sopro.model.Conditiontype; // <== deine Enum
// import de.sopro.repository.TriggerRepository;
import de.sopro.repository.TriggerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service //

@Transactional //
public class TriggerServiceImpl extends TriggerService {

  @Autowired
  private TriggerRepository triggerRepository;

  /*
  @Override //
  @Transactional(readOnly = true)
  public boolean checkTrigger(Long formId, Object object){
  if (formId == null || object == null) return false
  
  }

   */
}
