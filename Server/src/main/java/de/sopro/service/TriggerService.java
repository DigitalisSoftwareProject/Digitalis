package de.sopro.service;

import de.sopro.model.Trigger;
import de.sopro.model.Attribute;
import de.sopro.model.Conditiontype; // Enum
import de.sopro.model.Form;
import de.sopro.repository.AttributeRepository;
import de.sopro.repository.FormRepository;
// import de.sopro.repository.TriggerRepository;
import de.sopro.repository.TriggerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service //
/* Trigger-Check for Form. A Trigger is set off, if a condition is met. */
@Transactional //
public class TriggerService {

  @Autowired
  private AttributeRepository attributeRepository;

  @Autowired
  private TriggerRepository triggerRepository;

  @Autowired
  private FormRepository formRepository;

  // At least one Trigger needs to be set off.
  // dataObject Map = Key is attributeName and Value
  public Boolean checkTrigger(Long formId, Map<String, Object> dataObject) {
    if (formId == null || dataObject == null) {
      return false;
    }

    // get all Trigger from this form
    List<Trigger> triggers = getAllTriggersForForm(formId);
    // is one of those active
    for (Trigger trigger : triggers) {
      if (isTriggerActive(trigger, dataObject)) {
        return true; // yes, one of those triggers is active
      }
    }
    return false; // no trigger active
  }

  // get(in list) all trigger for this form.
  // with an indirection: Form - Attribute - Trigger
  public List<Trigger> getAllTriggersForForm(Long formId) {
    // get form object with the formId
    Form form = formRepository.findById(formId).orElse(null);
    // there is no form with this id, return an emptyList
    if (form == null) {
      return new ArrayList<>();
    }

    List<Attribute> attributes = attributeRepository.findByForm(form);
    // get all trigger for this attribute
    // with an indirection: Form-Attribute-Trigger
    List<Trigger> allTriggers = new ArrayList<>();
    for (Attribute attribute : attributes) {
      List<Trigger> triggers = triggerRepository.findByAttribute(attribute);
      allTriggers.addAll(triggers);// add them to list
    }
    return allTriggers;
  }

  // checks if just one trigger is set off
  private Boolean isTriggerActive(Trigger trigger, Map<String, Object> dataObject) {
    // get the attribute for this trigger
    Attribute attribute = trigger.getAttribute();
    String attributeName = attribute.getName();

    if (!dataObject.containsKey(attributeName)) {
      return false; // no attribute was found
    }

    // get value from the left side of the condition
    Object leftValue = dataObject.get(attributeName);
    // get the comparison value from the trigger/right side of the condition
    String rightValue = trigger.getRightCondition();

    // if value is Null, nothing to compare
    if (leftValue == null) {
      return false;
    }
    try {
      // compare
      return compare(leftValue.toString(), rightValue, trigger.getConditiontype());
    } catch (Exception e) {
      return false; // if there is an error, return false
    }
  }

  // compare two values based on the conditiontypes
  private Boolean compare(String left, String right, Conditiontype type) {
    switch (type) {
      case EQUAL:

        return left.equals(right);
      case NOTEQUAL:

        return !left.equals(right);
      case GREATER:
        // left value is bigger ( 60 > 50)
        return parseNumber(left) > parseNumber(right);
      case SMALLER:
        // left value is smaller ( 30 < 50)
        return parseNumber(left) < parseNumber(right);
      case CONTAINS:
        // left value contains right value
        return left.contains(right);
      case CONTAINSNOT:
        // left value doesnt contain right value
        return !left.contains(right);

      default:
        return false;
    }
  }

  // change string to number
  private double parseNumber(String value) {
    try {
      return Double.parseDouble(value);
    } catch (NumberFormatException e) {
      return 0; // if it is not a number
    }
  }

  // for test
  public TriggerService(AttributeRepository attributeRepository,
      TriggerRepository triggerRepository,
      FormRepository formRepository) {
    this.attributeRepository = attributeRepository;
    this.triggerRepository = triggerRepository;
    this.formRepository = formRepository;
  }
}
