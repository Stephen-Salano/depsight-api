CREATE TABLE version_conflicts (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    analysis_id uuid NOT NULL,
    key varchar NOT NULL,
    resolved_version varchar NOT NULL,
    requests jsonb NOT NULL
);

COMMENT ON TABLE version_conflicts IS 'One row per dependency version conflict detected during an analysis';
COMMENT ON COLUMN version_conflicts.id IS 'Unique identifier for this conflict';
COMMENT ON COLUMN version_conflicts.analysis_id IS 'Analysis run that detected the conflict';
COMMENT ON COLUMN version_conflicts.key IS 'Maven groupId:artifactId of the conflicting dependency, e.g. commons-logging:commons-logging';
COMMENT ON COLUMN version_conflicts.resolved_version IS 'Dependency version chosen by the resolver';
COMMENT ON COLUMN version_conflicts.requests IS 'Array of competing version requests, each with groupId, artifactId, version, and depth';

ALTER TABLE version_conflicts ADD FOREIGN KEY (analysis_id) REFERENCES analyses (id) DEFERRABLE INITIALLY IMMEDIATE;
