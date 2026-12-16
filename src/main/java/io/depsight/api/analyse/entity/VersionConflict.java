package io.depsight.api.analyse.entity;

import io.depsight.api.analyse.resolver.dto.VersionRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Setter
@Entity
@Table(name = "version_conflicts", schema = "public")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VersionConflict {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    @JoinColumn(name = "analysis_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Analysis analysis;

    @Column(name = "key", nullable = false)
    private String key;

    @Column(name = "resolved_version", nullable = false)
    private String resolvedVersion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private List<VersionRequest> requests;
}
