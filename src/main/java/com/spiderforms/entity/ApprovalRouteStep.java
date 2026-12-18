package com.spiderforms.entity;

import jakarta.persistence.*;

    @Entity
    @Table(
            name = "approval_route_step",
            uniqueConstraints = {
                    @UniqueConstraint(
                            columnNames = {"form_id", "step_order"}
                    )
            }
    )
    public class ApprovalRouteStep {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(optional = false)
        @JoinColumn(name = "form_id", nullable = false)
        private Form form;

        @ManyToOne(optional = false)
        @JoinColumn(name = "office_id", nullable = false)
        private User office;

        @Column(name = "step_order", nullable = false)
        private Integer stepOrder;

        public ApprovalRouteStep() {
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Form getForm() {
            return form;
        }

        public void setForm(Form form) {
            this.form = form;
        }

        public User getOffice() {
            return office;
        }

        public void setOffice(User office) {
            this.office = office;
        }

        public Integer getStepOrder() {
            return stepOrder;
        }

        public void setStepOrder(Integer stepOrder) {
            this.stepOrder = stepOrder;
        }
    }


