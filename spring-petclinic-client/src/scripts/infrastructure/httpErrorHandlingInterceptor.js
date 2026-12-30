'use strict';

/**
 * Global HTTP errors handler.
 */
angular.module('infrastructure')
    .factory('HttpErrorHandlingInterceptor', ['$q', function ($q) {
        return {
            responseError: function (response) {
                var error = response.data || {};
                var title = error.error || ('HTTP ' + response.status);
                var details = '';
                if (Array.isArray(error.errors) && error.errors.length > 0) {
                    details = error.errors.map(function (e) {
                        return (e.field ? e.field + ': ' : '') + (e.defaultMessage || e.message || '');
                    }).join('\r\n');
                } else if (error.message) {
                    details = error.message;
                }
                alert(details ? (title + '\r\n' + details) : title);
                return $q.reject(response);
            }
        };
    }]);