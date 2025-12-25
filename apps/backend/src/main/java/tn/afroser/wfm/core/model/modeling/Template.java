package tn.afroser.wfm.core.model.modeling;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.persistence.*;
import tn.afroser.wfm.core.model.*;
import tn.afroser.wfm.core.model.Version;
import tn.afroser.wfm.core.model.identity.ManagedRole;
import tn.afroser.wfm.core.model.identity.User;
import tn.afroser.wfm.core.model.identity.UserGroup;
import tn.afroser.wfm.identity.entity.UserVersionEntity;
import tn.afroser.wfm.modeling.entity.FieldTemplateListJsonConverter;

import java.time.Instant;
import java.util.List;

public interface Template extends DomainEntity {
    String getName();
    String getDescription();
    String getKey();
}
interface FormTemplate extends Template {
    Long getFormTemplateId();
    List<? extends FieldTemplate> getFieldTemplates();
}
interface FormTemplateVersion extends FormTemplate , Version {

}
// FieldTemplate is not versionned and have no FieldTemplateVersion , it doesnt exist outside a FormTemplate
interface FieldTemplate extends Template {
    FieldCategory getFieldCategory();
    String getLabel();
    String getHelpText();
    int getOrderIndex();
    boolean isRequired();
    <T extends PrimitiveFieldTemplate> T asPrimitiveFieldTemplate() throws UnsupportedOperationException;
    <T extends ComplexFieldTemplate> T asComplexFieldTemplate() throws UnsupportedOperationException;
}
enum FieldCategory {
    PRIMITIVE , COMPLEX
}
enum PrimitiveFieldType {
    INTEGER, DOUBLE, DATE, SELECT_OPTIONS, RADIO_BOXES,
    PHONE_NUMBER, EMAIL, TEXT_AREA, TEXT_FIELD, FILE_UPLOAD
}
enum ComplexFieldType {
    SECTION,
    REPEATING_SECTION
}
// INTEGER , DOUBLE , DATE , SELECT_OPTIONS , RADIO_BOXES, PHONE_NUMBER , EMAIL , TEXT_AREA , TEXT_FIELD , FILE_UPLOAD
interface PrimitiveFieldTemplate extends FieldTemplate {
    PrimitiveFieldType getDataType();
    String getDefaultValue();
    Integer getMinLength();
    Integer getMaxLength();
    String getRegex();
    @Override
    default FieldCategory getFieldCategory(){
        return FieldCategory.PRIMITIVE;
    }

    @Override
    PrimitiveFieldTemplate asPrimitiveFieldTemplate();

    @Override
    default ComplexFieldTemplate asComplexFieldTemplate(){
        throw new UnsupportedOperationException("ComplexFieldTemplate is not supported");
    }
}
// SECTION (Like a object in OOP),
// REPEATING_SECTION (A List of Object or a List of Primitive )
interface ComplexFieldTemplate extends FieldTemplate {
    List<? extends FieldTemplate> getChildrens();
    @Override
    default FieldCategory getFieldCategory(){
        return FieldCategory.COMPLEX;
    }
    @Override
    ComplexFieldTemplate asComplexFieldTemplate();

    @Override
    default PrimitiveFieldTemplate asPrimitiveFieldTemplate(){
        throw new UnsupportedOperationException("PrimitiveFieldTemplate is not supported");
    }
    ComplexFieldType getDataType();
    int getMinOccurrence();
    int getMaxOccurrence();
    boolean isCollapsible();
}



@Entity
class FormTemplateEntity implements FormTemplate , Versioned, Audited, SoftDeletable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long formTemplateId;
    private boolean softDeleted;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    private UserVersionEntity createdBy;
    private Instant updatedAt;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserVersionEntity updatedBy;
    @OneToMany(mappedBy = "owner", fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<FormTemplateVersionEntity> versions;

    @OneToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "latest_version_id")
    private FormTemplateVersionEntity latestVersion;

    @Override
    public Long getFormTemplateId() {
        return formTemplateId;
    }

    @Override
    public String getName() {
        return latestVersion.getName();
    }

    @Override
    public String getDescription() {
        return latestVersion.getDescription();
    }

    @Override
    public String getKey() {
        return latestVersion.getKey();
    }

    @Override
    public boolean isSoftDeleted() {
        return softDeleted;
    }

    @Override
    public List<? extends FormFieldTemplateEntity> getFieldTemplates() {
        return latestVersion.getFieldTemplates();
    }

    @Override
    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public UserVersionEntity getCreatedBy() {
        return createdBy;
    }

    @Override
    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public UserVersionEntity getUpdatedBy() {
        return updatedBy;
    }

    @Override
    public FormTemplateVersionEntity getLatestVersion() {
        return this.latestVersion;
    }

    @Override
    public List<FormTemplateVersionEntity> getVersions() {
        return this.versions;
    }

    public void setFormTemplateId(Long formTemplateId) {
        this.formTemplateId = formTemplateId;
    }

    public void setSoftDeleted(boolean softDeleted) {
        this.softDeleted = softDeleted;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public void setCreatedBy(UserVersionEntity createdBy) {
        this.createdBy = createdBy;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setUpdatedBy(UserVersionEntity updatedBy) {
        this.updatedBy = updatedBy;
    }
}
@Entity
class FormTemplateVersionEntity implements FormTemplateVersion , Audited , Version{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long versionId;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "form_template_id")
    private FormTemplateEntity owner;
    private String name;
    private String description;
    private String key;

    @Column(columnDefinition = "jsonb")
    @Convert(converter = FieldTemplateListJsonConverter.class)
    private List<FormFieldTemplateEntity> fieldTemplates;

    // VERSION PROPS
    private Long versionNumber;
    @Enumerated(EnumType.STRING)
    private VersionStatus versionStatus;
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "next_version_id")
    private FormTemplateVersionEntity nextVersion;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "previous_version_id")
    private FormTemplateVersionEntity previousVersion;
    private boolean rollbackVersion = false;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rollback_target_version_id")
    private FormTemplateVersionEntity rollbackTargetVersion;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    private UserVersionEntity createdBy;
    private Instant updatedAt;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserVersionEntity updatedBy;

    public FormTemplateVersionEntity(){}

    @Override
    public Long getVersionId() {
        return versionId;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public String getKey() {
        return key;
    }


    @Override
    public List<FormFieldTemplateEntity> getFieldTemplates() {
        return fieldTemplates;
    }

    @Override
    public Long getVersionNumber() {
        return versionNumber;
    }

    @Override
    public VersionStatus getVersionStatus() {
        return versionStatus;
    }

    @Override
    public FormTemplateVersionEntity getNextVersion() {
        return nextVersion;
    }

    @Override
    public FormTemplateVersionEntity getPreviousVersion() {
        return previousVersion;
    }

    @Override
    public FormTemplateVersionEntity getRollbackTargetVersion() {
        return rollbackTargetVersion;
    }

    @Override
    public boolean isRollbackVersion() {
        return rollbackVersion;
    }

    @Override
    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public UserVersionEntity getCreatedBy() {
        return createdBy;
    }

    @Override
    public Instant getUpdatedAt() {
        return updatedAt;
    }


    @Override
    public UserVersionEntity getUpdatedBy() {
        return updatedBy;
    }

    public void setVersionId(Long versionId) {
        this.versionId = versionId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setOwner(FormTemplateEntity owner) {
        this.owner = owner;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public void setFieldTemplates(List<FormFieldTemplateEntity> fieldTemplates) {
        this.fieldTemplates = fieldTemplates;
    }

    public void setVersionNumber(Long versionNumber) {
        this.versionNumber = versionNumber;
    }

    public void setVersionStatus(VersionStatus versionStatus) {
        this.versionStatus = versionStatus;
    }

    public void setNextVersion(FormTemplateVersionEntity nextVersion) {
        this.nextVersion = nextVersion;
    }

    public void setPreviousVersion(FormTemplateVersionEntity previousVersion) {
        this.previousVersion = previousVersion;
    }

    public void setRollbackTargetVersion(FormTemplateVersionEntity rollbackTargetVersion) {
        this.rollbackTargetVersion = rollbackTargetVersion;
    }

    public void setRollbackVersion(boolean rollbackVersion) {
        this.rollbackVersion = rollbackVersion;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public void setCreatedBy(UserVersionEntity createdBy) {
        this.createdBy = createdBy;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setUpdatedBy(UserVersionEntity updatedBy) {
        this.updatedBy = updatedBy;
    }

    @Override
    public FormTemplateEntity getOwner() {
        return this.owner;
    }

    @Override
    public FormTemplateVersion copy() {
        return null;
    }

    @Override
    public Long getFormTemplateId() {
        return this.owner.getFormTemplateId();
    }
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "fieldCategory")
@JsonSubTypes({
        @JsonSubTypes.Type(value = PrimitiveFieldTemplateEntity.class, name = "PRIMITIVE"),
        @JsonSubTypes.Type(value = ComplexFieldTemplateEntity.class, name = "COMPLEX")
})
abstract class FormFieldTemplateEntity implements FieldTemplate {
    private String name;
    private String description;
    private String key;
    private String label;
    private String helpText;
    private int orderIndex;
    private boolean isRequired;
    private FieldCategory fieldCategory;

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public String getKey() {
        return key;
    }

    @Override
    public String getLabel() {
        return label;
    }

    @Override
    public String getHelpText() {
        return helpText;
    }

    @Override
    public int getOrderIndex() {
        return orderIndex;
    }

    @Override
    public boolean isRequired() {
        return isRequired;
    }

    @Override
    public FieldCategory getFieldCategory() {
        return this.fieldCategory;
    }

    public void setFieldCategory(FieldCategory fieldCategory) {
        this.fieldCategory = fieldCategory;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public void setHelpText(String helpText) {
        this.helpText = helpText;
    }

    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }

    public void setRequired(boolean required) {
        isRequired = required;
    }



    @Override
    public <T extends PrimitiveFieldTemplate> T asPrimitiveFieldTemplate() throws UnsupportedOperationException {
        throw new UnsupportedOperationException("Not a PrimitiveFieldTemplate");
    }

    @Override
    public <T extends ComplexFieldTemplate> T asComplexFieldTemplate() throws UnsupportedOperationException {
        throw new UnsupportedOperationException("Not a ComplexFieldTemplate");
    }
}
@JsonTypeName("PRIMITIVE")
class PrimitiveFieldTemplateEntity extends FormFieldTemplateEntity implements PrimitiveFieldTemplate {
    private PrimitiveFieldType dataType;
    private String defaultValue;
    private Integer minLength;
    private Integer maxLength;
    private String regex;

    @Override
    public PrimitiveFieldType getDataType() {
        return dataType;
    }

    public void setDataType(PrimitiveFieldType dataType) {
        this.dataType = dataType;
    }

    @Override
    public String getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }

    @Override
    public Integer getMinLength() {
        return minLength;
    }

    public void setMinLength(Integer minLength) {
        this.minLength = minLength;
    }

    @Override
    public Integer getMaxLength() {
        return maxLength;
    }

    public void setMaxLength(Integer maxLength) {
        this.maxLength = maxLength;
    }

    @Override
    public String getRegex() {
        return regex;
    }

    public void setRegex(String regex) {
        this.regex = regex;
    }

    @Override
    public PrimitiveFieldTemplateEntity asPrimitiveFieldTemplate() {
        return this;
    }

}
@JsonTypeName("COMPLEX")
class ComplexFieldTemplateEntity extends FormFieldTemplateEntity implements ComplexFieldTemplate {
    private ComplexFieldType dataType;
    private int minOccurrence;
    private int maxOccurrence;
    private boolean collapsible;
    private List<FormFieldTemplateEntity> childrens;


    @Override
    public ComplexFieldType getDataType() {
        return dataType;
    }

    @Override
    public int getMinOccurrence() {
        return minOccurrence;
    }

    @Override
    public int getMaxOccurrence() {
        return maxOccurrence;
    }

    @Override
    public boolean isCollapsible() {
        return collapsible;
    }

    @Override
    public List<FormFieldTemplateEntity> getChildrens() {
        return childrens;
    }

    public void setDataType(ComplexFieldType dataType) {
        this.dataType = dataType;
    }

    public void setMinOccurrence(int minOccurrence) {
        this.minOccurrence = minOccurrence;
    }

    public void setMaxOccurrence(int maxOccurrence) {
        this.maxOccurrence = maxOccurrence;
    }

    public void setCollapsible(boolean collapsible) {
        this.collapsible = collapsible;
    }

    public void setChildrens(List<FormFieldTemplateEntity> childrens) {
        this.childrens = childrens;
    }

    @Override
    public ComplexFieldTemplate asComplexFieldTemplate() {
        return this;
    }
}


// Workflow
interface IPermissionConfig {

    <T extends User> List<T> getPermittedUsers();

    <T extends UserGroup> List<T> getPermittedGroups();

    <T extends ManagedRole> List<T> getPermittedUserRoles();

    /**
     * Aggregates users from users + groups + managed roles
     */
    <T extends User> List<T> getAllPermittedUsers();
}
interface IStarterConfig extends IPermissionConfig {
    <T extends User> boolean isUserPermittedToStart(T user);
}

interface IAccessConfig extends IPermissionConfig {
    <T extends User> boolean isUserPermittedToView(T user);
}

interface IHasStarterConfig {

    <T extends IStarterConfig> T getStarterConfig();

    default <U extends User> boolean canUserStart(U user) {
        return user != null
                && getStarterConfig() != null
                && getStarterConfig().isUserPermittedToStart(user);
    }
}

interface IHasAccessConfig {

    <T extends IAccessConfig> T getAccessConfig();

    default <U extends User> boolean canUserAccess(U user) {
        return user != null
                && getAccessConfig() != null
                && getAccessConfig().isUserPermittedToView(user);
    }
}
enum TaskAssignmentMode {
    NONE,               // any user can see & claim
    TO_USERS,
    TO_USER_GROUPS,
    TO_MANAGED_ROLES
}

interface IAssignmentConfig extends IPermissionConfig {

    TaskAssignmentMode getAssignmentMode();
    void setAssignmentMode(TaskAssignmentMode mode);

    default <U extends User> boolean isUserPermitted(U user) {
        if (user == null) return false;

        return switch (getAssignmentMode()) {
            case NONE -> true;
            case TO_USERS ->
                    getPermittedUsers().contains(user);
            case TO_USER_GROUPS ->
                    getPermittedGroups().stream()
                            .anyMatch(g -> g.getMembers().contains(user));
            case TO_MANAGED_ROLES ->
                    getPermittedUserRoles().stream()
                            .anyMatch(r -> r.getAssignedTo().contains(user));
        };
    }
}
interface IHasAssignmentConfig {
    <T extends IAssignmentConfig> T getAssignmentConfig();
}
interface WorkflowTemplate extends Template , IHasStarterConfig , IHasAccessConfig  {
    Long getWorkflowTemplateId();
    List<? extends StageTemplate> getStageTemplates();
    default Long getMaxDuration() {
        if (getStageTemplates() == null || getStageTemplates().isEmpty()) {
            return 0L;
        }

        return getStageTemplates().stream()
                .mapToLong(StageTemplate::getMaxDuration)
                .sum();
    }
}
interface  WorkflowTemplateVersion extends WorkflowTemplate , Version { }
enum StageTasksExecutionMode {
    SEQUENTIAL,
    PARALLEL
}
interface StageTemplate extends Template {
    List<? extends TaskTemplate> getTaskTemplates();
    StageTasksExecutionMode getTasksExecutionMode();
    int getOrderIndex();
    <T extends StageTemplate> T getNextStage();
    default String getNextStageKey(){
        return this.getNextStage().getKey();
    }

    <T extends StageTemplate> T getPreviousStage();
    default String getPreviousStageKey(){
        return this.getPreviousStage().getKey();
    }

    default Long getMaxDuration() {
        if (getTaskTemplates() == null || getTaskTemplates().isEmpty()) {
            return 0L;
        }
        return switch (getTasksExecutionMode()) {
            case SEQUENTIAL -> getTaskTemplates().stream()
                    .mapToLong(TaskTemplate::getMaxDuration)
                    .sum();
            case PARALLEL -> getTaskTemplates().stream()
                    .mapToLong(TaskTemplate::getMaxDuration)
                    .max()
                    .orElse(0L);
        };
    }
}
interface TaskTemplate extends Template , IHasAssignmentConfig {
    <T extends FormTemplate> T getFormTemplate();
    String getFormTemplateKey();
    boolean getIsRequired();
    Long getMaxDuration();
}
@Entity
class WorkflowTemplateEntity implements WorkflowTemplate , Versioned , Audited,SoftDeletable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long workflowTemplateId;
    private boolean softDeleted;

    @Column(columnDefinition = "jsonb")
    @Convert(converter = WorkflowTemplateLatestVersionJsonConverter.class)
    private WorkflowTemplateVersionEntity latestVersion;// in the json we just need the
    @Column(columnDefinition = "jsonb")
    @Convert(converter = WorkflowTemplateVersionsListJsonConverter.class)
    private List<WorkflowTemplateVersionEntity> versions;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    private UserVersionEntity createdBy;
    private Instant updatedAt;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserVersionEntity updatedBy;


    @Override
    public Long getWorkflowTemplateId() {
        return workflowTemplateId;
    }

    @Override
    public boolean isSoftDeleted() {
        return this.softDeleted;
    }

    @Override
    public WorkflowTemplateVersionEntity getLatestVersion() {
        return latestVersion;
    }

    @Override
    public List<WorkflowTemplateVersionEntity> getVersions() {
        return versions;
    }

    @Override
    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public UserVersionEntity getCreatedBy() {
        return createdBy;
    }

    @Override
    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public UserVersionEntity getUpdatedBy() {
        return updatedBy;
    }

    public void setWorkflowTemplateId(Long workflowTemplateId) {
        this.workflowTemplateId = workflowTemplateId;
    }

    public void setSoftDeleted(boolean softDeleted) {
        this.softDeleted = softDeleted;
    }

    public void setLatestVersion(WorkflowTemplateVersionEntity latestVersion) {
        this.latestVersion = latestVersion;
    }

    public void setVersions(List<WorkflowTemplateVersionEntity> versions) {
        this.versions = versions;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public void setCreatedBy(UserVersionEntity createdBy) {
        this.createdBy = createdBy;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setUpdatedBy(UserVersionEntity updatedBy) {
        this.updatedBy = updatedBy;
    }

    @Override
    public String getName() {
        return latestVersion.getName();
    }

    @Override
    public String getDescription() {
        return latestVersion.getDescription();
    }

    @Override
    public String getKey() {
        return latestVersion.getKey();
    }

    @Override
    public List<StageTemplateEntity> getStageTemplates() {
        return this.latestVersion.getStageTemplates();
    }

    @Override
    public WorkflowStarterConfig getStarterConfig() {
        return this.latestVersion.getStarterConfig();
    }

    @Override
    public WorkflowAccessConfig getAccessConfig() {
        return this.latestVersion.getAccessConfig();
    }
}
// NOT A SEPERATE TABLE , USE EMBEDDABLE same for all others configs
@Embeddable
class WorkflowAccessConfig implements IAccessConfig {
    @ElementCollection
    @CollectionTable(name = "workflow_access_permitted_users")
    private List<Long> permittedUsers;

    @ElementCollection
    @CollectionTable(name = "workflow_access_permitted_groups")
    private List<Long> permittedUserGroups;

    @ElementCollection
    @CollectionTable(name = "workflow_access_permitted_roles")
    private List<Long> permittedManagedRoles;

    @Override
    public List<Long> getPermittedUsers() {
        return this.permittedUsers;
    }

    @Override
    public List<Long> getPermittedGroups() {
        return this.permittedUserGroups;
    }

    @Override
    public List<Long> getPermittedUserRoles() {
        return this.permittedManagedRoles;
    }

    @Override
    public List<Long> getAllPermittedUsers() {
        throw new UnsupportedOperationException("Not implemented and will not be user");
    }

    @Override
    public <T extends User> boolean isUserPermittedToView(T user) {
        boolean isPermittedToView = false;
        for(Long userId:permittedUsers){
            if(userId.equals(user.getUserId())){
                isPermittedToView = true;
                break;
            }
        }
        for(Long permittedGroupId:permittedUserGroups){
            for(UserGroup group:user.getGroupMemberships()){
                if(permittedGroupId.equals(group.getGroupId())){
                    isPermittedToView =true;
                    break;
                }
            }
        }
        for(Long permittedRoleId:permittedManagedRoles){
            for(ManagedRole role:user.getAssignedManagedRoles()){
                if(permittedRoleId.equals(role.getRoleId())){
                    isPermittedToView =true;
                    break;
                }
            }
        }

        return isPermittedToView;
    }
}
@Embeddable
class WorkflowStarterConfig implements IStarterConfig {
    @ElementCollection
    @CollectionTable(name = "workflow_access_permitted_users")
    private List<Long> permittedUsers;

    @ElementCollection
    @CollectionTable(name = "workflow_access_permitted_groups")
    private List<Long> permittedUserGroups;

    @ElementCollection
    @CollectionTable(name = "workflow_access_permitted_roles")
    private List<Long> permittedManagedRoles;

    @Override
    public List<Long> getPermittedUsers() {
        return this.permittedUsers;
    }

    @Override
    public List<Long> getPermittedGroups() {
        return this.permittedUserGroups;
    }

    @Override
    public List<Long> getPermittedUserRoles() {
        return this.permittedManagedRoles;
    }

    @Override
    public List<Long> getAllPermittedUsers() {
        throw new UnsupportedOperationException("Not implemented and will not be user");
    }

    @Override
    public <T extends User> boolean isUserPermittedToStart(T user) {
        boolean isPermittedToView = false;
        for(Long userId:permittedUsers){
            if(userId.equals(user.getUserId())){
                isPermittedToView = true;
                break;
            }
        }
        for(Long permittedGroupId:permittedUserGroups){
            for(UserGroup group:user.getGroupMemberships()){
                if(permittedGroupId.equals(group.getGroupId())){
                    isPermittedToView =true;
                    break;
                }
            }
        }
        for(Long permittedRoleId:permittedManagedRoles){
            for(ManagedRole role:user.getAssignedManagedRoles()){
                if(permittedRoleId.equals(role.getRoleId())){
                    isPermittedToView =true;
                    break;
                }
            }
        }

        return isPermittedToView;
    }
}
// NOT A TABLE , Just a Serializable Json
// DOesnt Exist outside WorkflowTemplateEntity
class WorkflowTemplateVersionEntity implements WorkflowTemplateVersion , Audited , Version , IHasAccessConfig,IHasStarterConfig {

    private WorkflowTemplateEntity owner;
    private String name;
    private String description;
    private String key;
    private List<StageTemplateEntity> stageTemplates;
    private Long versionId;
    private Long versionNumber;
    private VersionStatus versionStatus;
    private WorkflowTemplateVersionEntity nextVersion; // when serialized as a json , this because just the .versionId
    private WorkflowTemplateVersionEntity previousVersion; // when serialized as a json , this because just the .versionId
    private boolean rollbackVersion;
    private WorkflowTemplateVersionEntity rollbackTargetVersion; // when serialized as a json , we keep just the .versionId

    private UserVersionEntity createdBy; // when serialized as a json , we keep just the .versionId
    private Instant createdAt;
    private UserVersionEntity updatedBy;  // when serialized as a json , we keep just the .versionId
    private Instant updatedAt;
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "permittedUsers", column = @Column(name = "access_permitted_users")),
            @AttributeOverride(name = "permittedUserGroups", column = @Column(name = "access_permitted_groups")),
            @AttributeOverride(name = "permittedManagedRoles", column = @Column(name = "access_permitted_roles"))
    })
    private WorkflowAccessConfig accessConfig;
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "permittedUsers", column = @Column(name = "starter_permitted_users")),
            @AttributeOverride(name = "permittedUserGroups", column = @Column(name = "starter_permitted_groups")),
            @AttributeOverride(name = "permittedManagedRoles", column = @Column(name = "starter_permitted_roles"))
    })
    private WorkflowStarterConfig starterConfig;


    @Override
    public Long getWorkflowTemplateId() {
        return this.owner.getWorkflowTemplateId();
    }
    @Override
    public WorkflowTemplateEntity getOwner() {
        return owner;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public String getKey() {
        return key;
    }

    @Override
    public List<StageTemplateEntity> getStageTemplates() {
        return stageTemplates;
    }

    @Override
    public Long getVersionId() {
        return versionId;
    }

    @Override
    public Long getVersionNumber() {
        return versionNumber;
    }

    @Override
    public VersionStatus getVersionStatus() {
        return versionStatus;
    }

    @Override
    public WorkflowTemplateVersionEntity getNextVersion() {
        return nextVersion;
    }

    @Override
    public WorkflowTemplateVersionEntity getPreviousVersion() {
        return previousVersion;
    }

    @Override
    public boolean isRollbackVersion() {
        return rollbackVersion;
    }

    @Override
    public WorkflowTemplateVersionEntity getRollbackTargetVersion() {
        return rollbackTargetVersion;
    }

    @Override
    public UserVersionEntity getCreatedBy() {
        return createdBy;
    }

    @Override
    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public UserVersionEntity getUpdatedBy() {
        return updatedBy;
    }

    @Override
    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setOwner(WorkflowTemplateEntity owner) {
        this.owner = owner;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public void setStageTemplates(List<StageTemplateEntity> stageTemplates) {
        this.stageTemplates = stageTemplates;
    }

    public void setVersionId(Long versionId) {
        this.versionId = versionId;
    }

    public void setVersionNumber(Long versionNumber) {
        this.versionNumber = versionNumber;
    }

    public void setVersionStatus(VersionStatus versionStatus) {
        this.versionStatus = versionStatus;
    }

    public void setNextVersion(WorkflowTemplateVersionEntity nextVersion) {
        this.nextVersion = nextVersion;
    }

    public void setPreviousVersion(WorkflowTemplateVersionEntity previousVersion) {
        this.previousVersion = previousVersion;
    }

    public void setRollbackVersion(boolean rollbackVersion) {
        this.rollbackVersion = rollbackVersion;
    }

    public void setRollbackTargetVersion(WorkflowTemplateVersionEntity rollbackTargetVersion) {
        this.rollbackTargetVersion = rollbackTargetVersion;
    }

    public void setCreatedBy(UserVersionEntity createdBy) {
        this.createdBy = createdBy;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedBy(UserVersionEntity updatedBy) {
        this.updatedBy = updatedBy;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public WorkflowStarterConfig getStarterConfig() {
        return this.starterConfig;
    }

    @Override
    public WorkflowAccessConfig getAccessConfig() {
        return this.accessConfig;
    }

    @Override
    public <T extends Version> T copy() {
        return null;
    }


}

// NOT A TABLE , Just a Serializable Json
// DOesnt Exist outside WorkflowTemplateVersionEntity
class StageTemplateEntity implements StageTemplate {

    private String name;
    private String description;
    private String key;
    private List<TaskTemplateEntity> taskTemplates;
    private StageTasksExecutionMode tasksExecutionMode;
    private StageTemplateEntity nextStage;  // when serialized as a json , we keep just the .key
    private StageTemplateEntity previousStage; // when serialized as a json , we keep just the .key
    private int orderIndex;

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public int getOrderIndex() {
        return this.orderIndex;
    }


    @Override
    public String getDescription() {
        return this.description;
    }
    @Override
    public String getKey() {
        return this.key;
    }
    @Override
    public List<TaskTemplateEntity> getTaskTemplates() {
        return this.taskTemplates;
    }

    @Override
    public StageTasksExecutionMode getTasksExecutionMode() {
        return this.tasksExecutionMode;
    }

    @Override
    public StageTemplateEntity getNextStage() {
        return this.nextStage;
    }

    @Override
    public StageTemplateEntity getPreviousStage() {
        return this.previousStage;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public void setTaskTemplates(List<TaskTemplateEntity> taskTemplates) {
        this.taskTemplates = taskTemplates;
    }

    public void setTasksExecutionMode(StageTasksExecutionMode tasksExecutionMode) {
        this.tasksExecutionMode = tasksExecutionMode;
    }

    public void setNextStage(StageTemplateEntity nextStage) {
        this.nextStage = nextStage;
    }

    public void setPreviousStage(StageTemplateEntity previousStage) {
        this.previousStage = previousStage;
    }

    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }
}
@Embeddable
class TaskAssignmentConfig implements IAssignmentConfig {
    @ElementCollection
    @CollectionTable(name = "workflow_access_permitted_users")
    private List<Long> permittedUsers;

    @ElementCollection
    @CollectionTable(name = "workflow_access_permitted_groups")
    private List<Long> permittedUserGroups;

    @ElementCollection
    @CollectionTable(name = "workflow_access_permitted_roles")
    private List<Long> permittedManagedRoles;
    @Enumerated(EnumType.STRING)
    private TaskAssignmentMode assignmentMode;

    @Override
    public List<Long> getPermittedUsers() {
        return this.permittedUsers;
    }

    @Override
    public List<Long> getPermittedGroups() {
        return this.permittedUserGroups;
    }

    @Override
    public List<Long> getPermittedUserRoles() {
        return this.permittedManagedRoles;
    }

    @Override
    public List<Long> getAllPermittedUsers() {
        throw new UnsupportedOperationException("Not implemented and will not be user");
    }

    public void setPermittedUsers(List<Long> permittedUsers) {
        this.permittedUsers = permittedUsers;
    }

    public List<Long> getPermittedUserGroups() {
        return permittedUserGroups;
    }

    public void setPermittedUserGroups(List<Long> permittedUserGroups) {
        this.permittedUserGroups = permittedUserGroups;
    }

    public List<Long> getPermittedManagedRoles() {
        return permittedManagedRoles;
    }

    public void setPermittedManagedRoles(List<Long> permittedManagedRoles) {
        this.permittedManagedRoles = permittedManagedRoles;
    }

    @Override
    public TaskAssignmentMode getAssignmentMode() {
        return this.assignmentMode;
    }

    @Override
    public void setAssignmentMode(TaskAssignmentMode mode) {
        this.assignmentMode = mode;
    }
}
// NOT A TABLE , Just a Serializable Json
// DOesnt Exist outside WorkflowTemplateVersionEntity
class TaskTemplateEntity implements TaskTemplate  {
    private String name;
    private String description;
    private String key;
    private boolean required;
    private FormTemplateEntity formTemplate;
    private Long maxDuration;
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "permittedUsers", column = @Column(name = "assignment_permitted_users")),
            @AttributeOverride(name = "permittedUserGroups", column = @Column(name = "assignment_permitted_groups")),
            @AttributeOverride(name = "permittedManagedRoles", column = @Column(name = "assignment_permitted_roles"))
    })
    private TaskAssignmentConfig assignmentConfig;
    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getDescription() {
        return this.description;
    }

    @Override
    public String getKey() {
        return this.key;
    }

    @Override
    public FormTemplateEntity getFormTemplate() {
        return this.formTemplate;
    }

    @Override
    public boolean getIsRequired() {
        return this.required;
    }

    @Override
    public Long getMaxDuration() {
        return this.maxDuration;
    }

    @Override
    public String getFormTemplateKey() {
        return formTemplate.getKey();
    }

    @Override
    public TaskAssignmentConfig getAssignmentConfig() {
        return this.assignmentConfig;
    }
}