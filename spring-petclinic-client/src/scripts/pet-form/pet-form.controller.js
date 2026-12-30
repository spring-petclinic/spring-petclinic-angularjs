'use strict';

angular.module('petForm')
    .controller('PetFormController', ['$http', '$state', '$stateParams', '$filter', function ($http, $state, $stateParams, $filter) {
        var self = this;
        var ownerId = $stateParams.ownerId || 0;

        function parseIsoDate(dateStr) {
            if (!dateStr) {
                return null;
            }
            var parts = String(dateStr).split('-');
            if (parts.length === 3) {
                return new Date(parseInt(parts[0], 10), parseInt(parts[1], 10) - 1, parseInt(parts[2], 10));
            }
            return new Date(dateStr);
        }

        $http.get('petTypes').then(function (resp) {
            self.types = resp.data;
        }).then(function () {

            var petId = $stateParams.petId || 0;

            if (petId) { // edit
                $http.get('owners/' + ownerId + '/pets/' + petId).then(function (resp) {
                    self.pet = resp.data;
                    self.pet.birthDate = parseIsoDate(self.pet.birthDate);
                    self.petTypeId = '' + self.pet.type.id;
                });
            } else {
                $http.get('owners/' + ownerId).then(function (resp) {
                    self.pet = {
                        owner: resp.data.firstName + ' ' + resp.data.lastName
                    };
                    self.petTypeId = '1';
                });
            }
        });

        self.submit = function () {
            var id = self.pet.id || 0;

            var data = {
                id: id,
                name: self.pet.name,
                birthDate: $filter('date')(self.pet.birthDate, 'yyyy-MM-dd'),
                typeId: parseInt(self.petTypeId, 10)
            };

            var req;
            if (id) {
                req = $http.put('owners/' + ownerId + '/pets/' + id, data);
            } else {
                req = $http.post('owners/' + ownerId + '/pets', data);
            }

            req.then(function () {
                $state.go('ownerDetails', {ownerId: ownerId});
            });
        };
    }]);
